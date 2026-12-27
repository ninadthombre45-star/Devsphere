
const API_URL = "http://localhost:8081";

// ========================================
// 1. LOGIN INFORMATION
// ========================================

const userId = Number(localStorage.getItem("userId"));
const username = localStorage.getItem("username");

if (!Number.isInteger(userId) || userId <= 0 || !username) {
    window.location.href = "login.html";
}

// ========================================
// 2. HTML ELEMENTS
// ========================================

const userList = document.getElementById("userList");
const userSearch = document.getElementById("userSearch");

const emptyChat = document.getElementById("emptyChat");
const activeChat = document.getElementById("activeChat");

const chatName = document.getElementById("chatName");
const chatUsername = document.getElementById("chatUsername");
const chatAvatar = document.getElementById("chatAvatar");

const messagesContainer = document.getElementById("messagesContainer");

const messageForm = document.getElementById("messageForm");
const messageInput = document.getElementById("messageInput");
const sendButton = document.getElementById("sendButton");

const connectionStatus = document.getElementById("connectionStatus");

const myUsername = document.getElementById("myUsername");
const myAvatar = document.getElementById("myAvatar");
const logoutLink = document.getElementById("logoutLink");

// ========================================
// 3. CHECK HTML ELEMENTS
// ========================================

const requiredElements = [
    userList,
    userSearch,
    emptyChat,
    activeChat,
    chatName,
    chatUsername,
    chatAvatar,
    messagesContainer,
    messageForm,
    messageInput,
    sendButton,
    connectionStatus,
    myUsername,
    myAvatar,
    logoutLink
];

if (requiredElements.some(element => !element)) {
    console.error("Some required HTML elements are missing. Check chat.html.");
    throw new Error("Chat HTML elements are missing.");
}

// ========================================
// 4. DISPLAY CURRENT USER
// ========================================

myUsername.innerText = username;
myAvatar.innerText = username.charAt(0).toUpperCase();

// ========================================
// 5. GLOBAL VARIABLES
// ========================================

let users = [];
let activeUser = null;
let activeConversationId = null;

let activeSubscription = null;
let stompClient = null;

// ========================================
// 6. LOAD ALL DEVELOPERS
// ========================================

function loadUsers() {

    fetch(`${API_URL}/api/chat/users/${userId}`)
        .then(response => {

            if (!response.ok) {
                throw new Error("Failed to load developers: " + response.status);
            }

            return response.json();

        })
        .then(result => {

            console.log("Developers received:", result);

            users = result;

            displayUsers(getFilteredUsers());

        })
        .catch(error => {

            console.error("Error loading developers:", error);

        });

}

// ========================================
// 7. SEARCH FILTER
// ========================================

function getFilteredUsers() {

    const search = userSearch.value.toLowerCase().trim();

    return users.filter(user => {

        return (
            (user.username || "").toLowerCase().includes(search) ||
            (user.fullName || "").toLowerCase().includes(search)
        );

    });

}

// ========================================
// 8. DISPLAY DEVELOPERS + UNREAD BADGE
// ========================================

function displayUsers(userArray) {

    userList.innerHTML = "";

    if (!userArray || userArray.length === 0) {

        userList.innerHTML =
            '<div class="no-users">No other developers registered yet.</div>';

        return;
    }

    userArray.forEach(user => {

        const button = document.createElement("button");

        button.type = "button";
        button.className = "contact-item";

        if (activeUser && Number(activeUser.id) === Number(user.id)) {
            button.classList.add("selected");
        }

        // Avatar
        const avatar = document.createElement("div");

        avatar.className = "avatar";

        avatar.textContent =
            (user.fullName || user.username || "?")
                .charAt(0)
                .toUpperCase();

        // Developer information
        const info = document.createElement("div");

        info.className = "contact-info";

        const name = document.createElement("strong");

        name.textContent = user.fullName || user.username;

        const userName = document.createElement("small");

        userName.textContent = "@" + user.username;

        info.appendChild(name);
        info.appendChild(userName);

        button.appendChild(avatar);
        button.appendChild(info);

        // ========================================
        // UNREAD MESSAGE BADGE
        // ========================================

        const unreadCount = Number(user.unreadCount) || 0;

        if (unreadCount > 0) {

            const badge = document.createElement("span");

            badge.className = "unread-count-badge";

            badge.textContent = unreadCount > 99 ? "99+" : unreadCount;

            badge.title = unreadCount + " unread messages";

            badge.style.cssText = `
                display: inline-flex;
                align-items: center;
                justify-content: center;
                min-width: 21px;
                height: 21px;
                padding: 0 6px;
                margin-left: auto;
                background: #ff304f;
                color: white;
                border-radius: 50px;
                font-size: 11px;
                font-weight: 700;
                box-sizing: border-box;
                box-shadow: 0 0 12px rgba(255, 48, 79, 0.45);
                flex-shrink: 0;
            `;

            button.appendChild(badge);
        }

        button.addEventListener("click", function() {

            openConversation(user);

        });

        userList.appendChild(button);

    });

}

// ========================================
// 9. ESCAPE HTML
// ========================================

function escapeHTML(value) {

    return String(value).replace(/[&<>"']/g, character => {

        const entities = {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        };

        return entities[character];

    });

}

// ========================================
// 10. SEARCH DEVELOPERS
// ========================================

userSearch.addEventListener("input", function() {

    displayUsers(getFilteredUsers());

});

// ========================================
// 11. CONNECT WEBSOCKET
// ========================================

function connectWebSocket() {

    if (typeof StompJs === "undefined") {

        console.error("STOMP library not loaded. Check chat.html script imports.");

        connectionStatus.innerText = "WebSocket library unavailable";

        return;
    }

    stompClient = new StompJs.Client({

        brokerURL: `ws://${window.location.host}/ws`,

        reconnectDelay: 5000,

        heartbeatIncoming: 10000,

        heartbeatOutgoing: 10000

    });

    // CONNECTION SUCCESS
    stompClient.onConnect = function() {

        console.log("WebSocket connected!");

        connectionStatus.innerHTML =
            '<span class="status-dot"></span> Connected';

        connectionStatus.classList.add("connected");

        updateSendButton();

        subscribeToConversation();

    };

    // SERVER ERROR
    stompClient.onStompError = function(frame) {

        console.error(
            "WebSocket error:",
            frame.headers["message"],
            frame.body
        );

        connectionStatus.innerText = "Connection error";

        connectionStatus.classList.remove("connected");

        updateSendButton();

    };

    // CONNECTION CLOSED
    stompClient.onWebSocketClose = function() {

        console.log("WebSocket disconnected.");

        connectionStatus.innerText = "Reconnecting...";

        connectionStatus.classList.remove("connected");

        updateSendButton();

    };

    stompClient.activate();

}

// ========================================
// 12. OPEN CONVERSATION
// ========================================

function openConversation(user) {

    activeUser = user;

    activeConversationId = null;

    emptyChat.style.display = "none";
    activeChat.style.display = "flex";

    chatName.innerText = user.fullName || user.username;

    chatUsername.innerText = "@" + user.username;

    chatAvatar.innerText =
        (user.fullName || user.username)
            .charAt(0)
            .toUpperCase();

    messagesContainer.innerHTML =
        '<div class="welcome-message">Loading conversation...</div>';

    messageInput.value = "";

    updateSendButton();

    displayUsers(getFilteredUsers());

    fetch(
        `${API_URL}/api/chat/conversation?userId=${userId}&otherUserId=${user.id}`
    )

        .then(response => {

            if (!response.ok) {
                throw new Error(
                    `Unable to open conversation. HTTP ${response.status}`
                );
            }

            return response.json();

        })

        .then(conversation => {

            activeConversationId = conversation.id;

            return loadMessages(conversation.id);

        })

        .then(() => {

            // Refresh unread counts after backend marks messages as seen.
            loadUsers();

            subscribeToConversation();

            updateSendButton();

        })

        .catch(error => {

            console.error("Conversation error:", error);

            messagesContainer.innerHTML =
                '<div class="welcome-message">Unable to load conversation. Please try again.</div>';

        });

}

// ========================================
// 13. LOAD PREVIOUS MESSAGES
// ========================================

function loadMessages(conversationId) {

    return fetch(
        `${API_URL}/api/chat/messages/${conversationId}?userId=${userId}`
    )

        .then(response => {

            if (!response.ok) {
                throw new Error(
                    `Unable to load messages. HTTP ${response.status}`
                );
            }

            return response.json();

        })

        .then(messages => {

            messagesContainer.innerHTML = "";

            if (messages.length === 0) {

                messagesContainer.innerHTML =
                    '<div class="welcome-message">No messages yet. Say hello!</div>';

                return;

            }

            messages.forEach(message => {

                displayMessage(message);

            });

            scrollToBottom();

        });

}

// ========================================
// 14. SUBSCRIBE TO LIVE MESSAGES
// ========================================

function subscribeToConversation() {

    if (!stompClient || !stompClient.connected) {
        return;
    }

    if (!activeConversationId) {
        return;
    }

    if (activeSubscription) {

        activeSubscription.unsubscribe();

        activeSubscription = null;

    }

    activeSubscription = stompClient.subscribe(

        `/topic/conversations/${activeConversationId}`,

        function(message) {

            const receivedMessage = JSON.parse(message.body);

            // Show the received message.
            displayMessage(receivedMessage);

            scrollToBottom();

            // If someone else sends a message while this chat is open,
            // reload messages so the backend can mark them as seen.
            if (Number(receivedMessage.senderId) !== userId) {

                loadMessages(activeConversationId)
                    .then(() => {
                        loadUsers();
                    })
                    .catch(error => {
                        console.error("Unable to refresh messages:", error);
                    });

            }

        }

    );

}

// ========================================
// 15. DISPLAY MESSAGE
// ========================================

function displayMessage(message) {

    if (
        message.id &&
        messagesContainer.querySelector(
            `[data-message-id="${message.id}"]`
        )
    ) {
        return;
    }

    const welcomeMessage =
        messagesContainer.querySelector(".welcome-message");

    if (welcomeMessage) {
        welcomeMessage.remove();
    }

    const messageRow = document.createElement("div");

    messageRow.className = "message-row";

    if (message.id) {
        messageRow.dataset.messageId = message.id;
    }

    if (Number(message.senderId) === userId) {

        messageRow.classList.add("mine");

    }

    const bubble = document.createElement("div");

    bubble.className = "message-bubble";

    bubble.textContent = message.content;

    const time = document.createElement("div");

    time.className = "message-time";

    time.textContent = formatTime(message.sentAt);

    messageRow.appendChild(bubble);

    messageRow.appendChild(time);

    messagesContainer.appendChild(messageRow);

}

// ========================================
// 16. FORMAT MESSAGE TIME
// ========================================

function formatTime(dateTime) {

    const date = new Date(dateTime);

    if (Number.isNaN(date.getTime())) {
        return "";
    }

    return date.toLocaleTimeString([], {

        hour: "2-digit",

        minute: "2-digit"

    });

}

// ========================================
// 17. SCROLL TO LATEST MESSAGE
// ========================================

function scrollToBottom() {

    messagesContainer.scrollTop =
        messagesContainer.scrollHeight;

}

// ========================================
// 18. UPDATE SEND BUTTON
// ========================================

function updateSendButton() {

    const ready =
        activeConversationId !== null &&
        stompClient !== null &&
        stompClient.connected;

    messageInput.disabled = !ready;

    sendButton.disabled = !ready;

}

// ========================================
// 19. SEND MESSAGE
// ========================================

messageForm.addEventListener("submit", function(event) {

    event.preventDefault();

    const content = messageInput.value.trim();

    if (!content) {
        return;
    }

    if (!stompClient || !stompClient.connected) {

        alert("Chat connection is not ready yet.");

        return;

    }

    if (!activeConversationId) {
        return;
    }

    const messageData = {

        conversationId: activeConversationId,

        senderId: userId,

        content: content

    };

    stompClient.publish({

        destination: "/app/chat.send",

        body: JSON.stringify(messageData)

    });

    messageInput.value = "";

    messageInput.focus();

});

// ========================================
// 20. REFRESH UNREAD COUNTS AUTOMATICALLY
// ========================================

// Refresh every 5 seconds so that a user sees new unread
// message badges even when another conversation is open.

const unreadRefreshInterval = setInterval(function() {

    loadUsers();

}, 5000);

// ========================================
// 21. LOGOUT
// ========================================

logoutLink.addEventListener("click", function(event) {

    event.preventDefault();

    clearInterval(unreadRefreshInterval);

    if (stompClient && stompClient.active) {
        stompClient.deactivate();
    }

    localStorage.removeItem("userId");

    localStorage.removeItem("username");

    window.location.href = "login.html";

});

// ========================================
// 22. START APPLICATION
// ========================================

loadUsers();

connectWebSocket();
