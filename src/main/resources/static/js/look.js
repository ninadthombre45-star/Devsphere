// Design style picker, shown on every page
(function () {
    const looks = { glass: "Glassmorphism", neumorphism: "Neumorphism", brutalism: "Brutalism",
        liquid: "Liquid Glass", spatial: "Spatial UI", maximalism: "Maximalism" };
    let look = localStorage.getItem("look");
    if (!looks[look]) look = "glass";
    document.documentElement.dataset.style = look;

    document.addEventListener("DOMContentLoaded", () => {
        const pickers = [];
        function picker(parent) {
            if (!parent) return;
            const select = document.createElement("select");
            select.setAttribute("aria-label", "Design style");
            Object.entries(looks).forEach(([value, name]) => select.add(new Option(name, value)));
            select.value = look;
            select.style.cssText = "padding:9px;width:auto;cursor:pointer";
            select.onchange = () => {
                look = select.value;
                document.documentElement.dataset.style = look;
                localStorage.setItem("look", look);
                pickers.forEach(p => p.value = look);
            };
            pickers.push(select);
            parent.appendChild(select);
        }
        picker(document.querySelector(".ui-fab"));
        picker(document.querySelector(".ui-seg")?.parentElement);
    });
})();
