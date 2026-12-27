// The same sidebar on every signed-in page
(function () {
    const page = location.pathname.split("/").pop().replace(".html", "");
    const pages = [["dashboard", "⌂", "Dashboard"], ["projects", "▣", "Projects"], ["chat", "💬", "Chat"],
        ["diary", "📝", "Diary"], ["vault", "🔐", "Vault"], ["profile", "👤", "Profile"]];
    if (!pages.some(p => p[0] === page)) return;
    if (!localStorage.getItem("userId")) { location.replace("login.html"); return; }

    document.addEventListener("DOMContentLoaded", () => {
        const nav = document.createElement("nav");
        nav.className = "shell";
        nav.innerHTML = pages.map(([id, icon, name]) =>
            `<a href="${id}.html" title="${name}" ${id === page ? 'aria-current="page"' : ""}>${icon} <span>${name}</span></a>`
        ).join("") + '<a href="login.html" class="out" title="Logout">⇥ <span>Logout</span></a>';
        nav.querySelector(".out").onclick = event => {
            if (!confirm("Are you sure you want to logout?")) { event.preventDefault(); return; }
            localStorage.removeItem("userId");
            localStorage.removeItem("username");
        };
        const controls = document.querySelector(".ui-fab");
        if (controls) { controls.style.bottom = ""; nav.appendChild(controls); }
        document.body.prepend(nav);
        document.body.classList.add("has-shell");
    });

    // Soft spotlight that follows the pointer over cards
    document.addEventListener("pointermove", event => {
        const card = event.target.closest?.(".stat,.stat-card,.project-card,.vault-card,.entry");
        if (!card) return;
        const box = card.getBoundingClientRect();
        card.style.setProperty("--x", event.clientX - box.left + "px");
        card.style.setProperty("--y", event.clientY - box.top + "px");
    });
})();
