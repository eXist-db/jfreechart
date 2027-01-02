/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 *
 * Filters the charts, and groups them by data type.
 *
 * The selection is stored in the fragment of the URL, so it can be bookmarked and is kept when the image type changes.
 */
(() => {
    const container = document.getElementById("charts");
    const form = document.getElementById("filter");
    if (!container || !form) {
        return;
    }

    const text = document.getElementById("filter-text");
    const type = document.getElementById("filter-type");
    const group = document.getElementById("filter-group");
    const count = document.getElementById("filter-count");
    const noCharts = document.getElementById("no-charts");
    const imageTypes = document.querySelectorAll('a[href^="?imageType="]');

    const charts = [...container.querySelectorAll(".chart")].map(element => {
        const name = element.querySelector(".chart-name");
        const link = element.querySelector(".show-data");
        return {
            element,
            link,
            type: element.dataset.type,
            // Bootstrap removes the title when it shows the tooltip
            words: [name.textContent, name.title, element.dataset.type].join(" ").toLowerCase()
        };
    });

    const groupBy = (items, getKey) => {
        const result = new Map();
        for (const item of items) {
            const key = getKey(item);
            result.set(key, [...(result.get(key) ?? []), item]);
        }
        return result;
    };

    const createElement = (name, className, ...children) => {
        const element = document.createElement(name);
        element.className = className;
        element.append(...children);
        return element;
    };

    const types = [...groupBy(charts, chart => chart.type)].sort(([a], [b]) => a.localeCompare(b));
    for (const [name, items] of types) {
        type.add(new Option(`${name} (${items.length})`, name));
    }

    /** All charts that use the same document, with one link to it. */
    const createDataSet = items => {
        const link = items[0].link.cloneNode(true);
        const name = createElement("code", "text-break", link.getAttribute("href").split("/").pop());
        const header = createElement("div", "card-header d-flex gap-3 align-items-center justify-content-between", name, link);
        const content = items.length === 1
            ? items[0].element
            : createElement("div", "charts", ...items.map(item => item.element));
        return createElement("div", `data-set card${items.length === 1 ? "" : " data-set-large"}`, header, content);
    };

    const createGroup = ([name, items]) => {
        const heading = createElement("h2", "h4 mt-4 mb-3", `${name} `,
            createElement("span", "badge text-bg-secondary", String(items.length)));
        // the documents with the most charts are the first ones, because these use the full width
        const dataSets = [...groupBy(items, item => item.link.href).values()].sort((a, b) => b.length - a.length);
        return createElement("section", "", heading, createElement("div", "charts", ...dataSets.map(createDataSet)));
    };

    const update = () => {
        const words = text.value.toLowerCase().split(/\s+/).filter(Boolean);
        const selected = charts.filter(chart =>
            (!type.value || chart.type === type.value) && words.every(word => chart.words.includes(word)));

        container.classList.toggle("charts", !group.checked);
        container.replaceChildren(...(group.checked
            ? types.map(([name]) => [name, selected.filter(chart => chart.type === name)])
                .filter(([, items]) => items.length)
                .map(createGroup)
            : selected.map(chart => chart.element)));

        count.textContent = selected.length === charts.length
            ? `${charts.length} charts`
            : `${selected.length} of ${charts.length} charts`;
        noCharts.hidden = selected.length > 0;

        const state = new URLSearchParams();
        if (text.value.trim()) {
            state.set("search", text.value.trim());
        }
        if (type.value) {
            state.set("type", type.value);
        }
        if (group.checked) {
            state.set("group", "type");
        }
        const hash = String(state);
        history.replaceState(null, "", hash ? `#${hash}` : location.pathname + location.search);
        for (const link of imageTypes) {
            link.hash = hash;
        }
    };

    const restore = () => {
        const state = new URLSearchParams(location.hash.slice(1));
        text.value = state.get("search") ?? "";
        type.value = state.get("type") ?? "";
        if (type.selectedIndex < 0) {
            type.value = "";
        }
        group.checked = state.get("group") === "type";
        update();
    };

    form.addEventListener("input", () => {
        update();
        // the toolbar stays visible while scrolling, show the first result below it
        const top = container.getBoundingClientRect().top - form.closest(".toolbar").offsetHeight;
        if (top < 0) {
            window.scrollBy({top, behavior: "instant"});
        }
    });
    form.addEventListener("submit", event => event.preventDefault());
    document.getElementById("filter-reset").addEventListener("click", () => {
        text.value = "";
        type.value = "";
        update();
        text.focus();
    });
    window.addEventListener("hashchange", restore);

    // without Bootstrap the browser shows the titles
    if (window.bootstrap) {
        for (const name of container.querySelectorAll('[data-bs-toggle="tooltip"]')) {
            new window.bootstrap.Tooltip(name);
        }
    }

    form.hidden = false;
    restore();
})();
