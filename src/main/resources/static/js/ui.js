// Theme, quick menu and small interactions shared by all pages
(function () {
    const media = matchMedia("(prefers-color-scheme: light)");
    const read = () => { try { return localStorage.getItem("theme") || "dark"; } catch (e) { return "dark"; } };
    let choice = read();

    function apply() {
        const theme = choice === "system" ? (media.matches ? "light" : "dark") : choice;
        document.documentElement.dataset.theme = theme;
        document.querySelectorAll("[data-choice]").forEach(b =>
            b.setAttribute("aria-pressed", String(b.dataset.choice === choice)));
        const toggle = document.getElementById("uiToggle");
        if (toggle) toggle.textContent = theme === "light" ? "🌙 Dark" : "☀️ Light";
    }
    function setTheme(value) {
        choice = value;
        try { localStorage.setItem("theme", value); } catch (e) {}
        apply();
    }
    const flip = () => setTheme(document.documentElement.dataset.theme === "light" ? "dark" : "light");
    apply(); // runs before the page is drawn, so there is no flash
    media.addEventListener("change", apply);
    addEventListener("storage", () => { choice = read(); apply(); });

    function make(tag, props, parent) {
        const node = Object.assign(document.createElement(tag), props);
        parent.appendChild(node);
        return node;
    }

    document.addEventListener("DOMContentLoaded", () => {
        const loggedIn = !!localStorage.getItem("userId");
        const fab = make("div", { className: "ui-fab" }, document.body);
        if (location.pathname.endsWith("chat.html")) fab.style.bottom = "96px"; // keep clear of the message box
        make("button", { id: "uiToggle", type: "button", onclick: flip }, fab);

        // Quick menu (Ctrl+K)
        const pal = make("div", { className: "ui-pal", hidden: true }, document.body);
        const box = make("div", { className: "ui-box" }, pal);
        const search = make("input", { placeholder: "Jump to..." }, box);
        const go = page => () => location.href = page;
        const items = (loggedIn
            ? [["Dashboard", "dashboard"], ["Projects", "projects"], ["Chat", "chat"],
               ["Diary", "diary"], ["Vault", "vault"], ["Profile", "profile"]]
            : [["Login", "login"], ["Sign up", "signup"]])
            .map(([name, page]) => [name, go(page + ".html")]);
        items.push(["Switch theme", flip]);
        const buttons = items.map(([name, run]) => make("button",
            { type: "button", textContent: name, onclick: () => { pal.hidden = true; run(); } }, box));
        const open = () => {
            pal.hidden = false; search.value = "";
            buttons.forEach(b => b.hidden = false);
            search.focus();
        };
        make("button", { type: "button", textContent: "⌘ Menu", title: "Ctrl+K", onclick: open }, fab);
        search.oninput = () => buttons.forEach(b =>
            b.hidden = !b.textContent.toLowerCase().includes(search.value.toLowerCase()));
        search.onkeydown = e => { if (e.key === "Enter") buttons.find(b => !b.hidden)?.click(); };
        pal.onclick = e => { if (e.target === pal) pal.hidden = true; };
        addEventListener("keydown", e => {
            if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k") { e.preventDefault(); open(); }
            if (e.key === "Escape") pal.hidden = true;
        });

        document.querySelectorAll("[data-choice]").forEach(b => b.onclick = () => setTheme(b.dataset.choice));
        apply();

        // Count-up effect whenever a statistic is filled in
        document.querySelectorAll(".stat h2, .stat-card h3").forEach(el => {
            const watcher = new MutationObserver(() => {
                const target = Number(el.textContent);
                if (!Number.isInteger(target) || target < 1) return;
                watcher.disconnect();
                const start = performance.now();
                (function step(now) {
                    const t = Math.min(1, Math.max(0, (now - start) / 700));
                    el.textContent = Math.round(target * t);
                    if (t < 1) requestAnimationFrame(step);
                })(start);
            });
            watcher.observe(el, { childList: true });
        });

        // Time-based greeting on the dashboard
        const title = document.querySelector(".welcome h1");
        if (title) {
            const hour = new Date().getHours();
            const part = hour < 12 ? "morning" : hour < 17 ? "afternoon" : "evening";
            title.textContent = `Good ${part}, ${localStorage.getItem("username") || "developer"} 👋`;
        }
    });
})();
