/*
 * SPDX-FileCopyrightText: 2027 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 *
 * Enlarges a chart after a click on it. The next click, or the Escape key, puts it back in its place.
 */
(() => {
    const container = document.getElementById("charts");
    if (!container) {
        return;
    }

    const DURATION = 250;

    const dialog = document.createElement("dialog");
    dialog.className = "enlarged";
    document.body.append(dialog);

    // the chart on the page, while it is enlarged
    let original;
    let closing = false;

    /** Make an image work like a button, also with the keyboard. */
    const makeButton = image => {
        image.tabIndex = 0;
        image.setAttribute("role", "button");
    };

    /** Get the transformation that puts the enlarged image exactly on top of the chart on the page. */
    const getStart = image => {
        const from = original.getBoundingClientRect();
        const style = getComputedStyle(original);
        const left = from.left + parseFloat(style.paddingLeft);
        const top = from.top + parseFloat(style.paddingTop);
        const width = from.right - parseFloat(style.paddingRight) - left;
        const to = image.getBoundingClientRect();
        return `translate(${left - to.left}px, ${top - to.top}px) scale(${width / to.width})`;
    };

    const animate = (image, reverse) => {
        // measure the image without the previous animation
        for (const animation of image.getAnimations()) {
            animation.cancel();
        }
        return image.animate([{transform: getStart(image)}, {transform: "none"}], {
            duration: window.matchMedia("(prefers-reduced-motion: reduce)").matches ? 0 : DURATION,
            direction: reverse ? "reverse" : "normal",
            easing: "ease-in-out",
            fill: reverse ? "forwards" : "none"
        });
    };

    const restore = () => {
        original?.classList.remove("is-enlarged");
        original = undefined;
        closing = false;
        dialog.replaceChildren();
    };

    const open = chart => {
        original = chart;
        const image = chart.cloneNode();
        image.removeAttribute("class");
        image.loading = "eager";
        dialog.setAttribute("aria-label", chart.alt);
        dialog.replaceChildren(image);
        dialog.showModal();
        chart.classList.add("is-enlarged");
        animate(image, false);
    };

    const close = () => {
        if (closing || !original) {
            return;
        }
        closing = true;
        dialog.classList.add("is-closing");
        animate(dialog.firstElementChild, true).onfinish = () => {
            dialog.classList.remove("is-closing");
            // must be visible before the dialog closes, to get the focus back
            original?.classList.remove("is-enlarged");
            dialog.close();
        };
    };

    container.querySelectorAll(".chart img").forEach(makeButton);

    container.addEventListener("click", event => {
        const chart = event.target.closest(".chart img");
        if (chart) {
            open(chart);
        }
    });
    dialog.addEventListener("click", close);
    dialog.addEventListener("cancel", event => {
        event.preventDefault();
        close();
    });
    dialog.addEventListener("close", restore);

    for (const element of [container, dialog]) {
        element.addEventListener("keydown", event => {
            if ((event.key === "Enter" || event.key === " ") && event.target.matches("img")) {
                event.preventDefault();
                event.target.click();
            }
        });
    }
})();
