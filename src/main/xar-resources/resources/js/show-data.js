/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 *
 * Shows the XML data of a chart in a popup window.
 *
 * Without this script the links just open the XML document.
 */
(() => {
    const MARKUP = /(<!--[\s\S]*?-->)|(<\?[\s\S]*?\?>)|(<!\[CDATA\[[\s\S]*?\]\]>)|(<\/?[^\s/>!?]+)((?:"[^"]*"|'[^']*'|[^>"'])*?)(\/?>)/g;
    const ATTRIBUTE = /([^\s=]+)(\s*=\s*)("[^"]*"|'[^']*')/g;

    const INDENT = "    ";

    const escapeText = text => text.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");

    const serialize = (node, indent) => {
        switch (node.nodeType) {
            case Node.ELEMENT_NODE: {
                const attributes = [...node.attributes].map(({name, value}) => ` ${name}="${escapeText(value).replace(/"/g, "&quot;")}"`);
                const tag = `<${node.nodeName}${attributes.join("")}`;
                const children = [...node.childNodes];
                if (!children.length) {
                    return `${tag}/>`;
                }
                // white space is only added when there is no other text
                const isText = child => child.nodeType === Node.TEXT_NODE || child.nodeType === Node.CDATA_SECTION_NODE;
                const hasText = !node.children.length || children.some(child => isText(child) && child.data.trim());
                const content = hasText
                    ? children.map(child => serialize(child, "")).join("")
                    : `${serializeLines(children, indent + INDENT)}\n${indent}`;
                return `${tag}>${content}</${node.nodeName}>`;
            }
            case Node.TEXT_NODE:
                return escapeText(node.data);
            case Node.CDATA_SECTION_NODE:
                return `<![CDATA[${node.data}]]>`;
            case Node.COMMENT_NODE:
                return `<!--${node.data}-->`;
            case Node.PROCESSING_INSTRUCTION_NODE:
                return `<?${node.target} ${node.data}?>`;
            default:
                return "";
        }
    };

    const serializeLines = (nodes, indent) => nodes
        .filter(node => node.nodeType !== Node.TEXT_NODE)
        .map(node => `\n${indent}${serialize(node, indent)}`)
        .join("");

    /** Put each element on its own line. Text that is not XML is not changed. */
    const format = xml => {
        const xmlDocument = new DOMParser().parseFromString(xml, "application/xml");
        return xmlDocument.querySelector("parsererror") ? xml : serializeLines([...xmlDocument.childNodes], "").trim();
    };

    const append = (parent, className, text) => {
        if (text) {
            const span = document.createElement("span");
            span.className = className;
            span.textContent = text;
            parent.append(span);
        }
    };

    const appendAttributes = (parent, text) => {
        let end = 0;
        for (const match of text.matchAll(ATTRIBUTE)) {
            parent.append(text.slice(end, match.index));
            append(parent, "xml-attribute", match[1]);
            parent.append(match[2]);
            append(parent, "xml-value", match[3]);
            end = match.index + match[0].length;
        }
        parent.append(text.slice(end));
    };

    /** Convert XML text to elements with a class for each kind of markup; the text itself does not change. */
    const highlight = xml => {
        const result = document.createDocumentFragment();
        let end = 0;
        for (const match of xml.matchAll(MARKUP)) {
            const [all, comment, instruction, cdata, tag, attributes, close] = match;
            result.append(xml.slice(end, match.index));
            append(result, "xml-comment", comment);
            append(result, "xml-instruction", instruction);
            append(result, "xml-value", cdata);
            if (tag) {
                append(result, "xml-tag", tag);
                appendAttributes(result, attributes);
                append(result, "xml-tag", close);
            }
            end = match.index + all.length;
        }
        result.append(xml.slice(end));
        return result;
    };

    const dialog = document.createElement("dialog");
    dialog.className = "data";
    dialog.setAttribute("aria-labelledby", "data-title");
    dialog.innerHTML = `
        <header class="d-flex gap-3 align-items-center justify-content-between p-3 border-bottom">
            <h2 id="data-title" class="h5 text-break mb-0"></h2>
            <button type="button" class="btn-close" aria-label="Close"></button>
        </header>
        <pre class="p-3 mb-0" tabindex="0"><code></code></pre>`;
    document.body.append(dialog);

    const title = dialog.querySelector("h2");
    const code = dialog.querySelector("code");

    dialog.querySelector("button").addEventListener("click", () => dialog.close());
    dialog.addEventListener("click", event => {
        // the content covers the whole dialog, so this is a click next to it
        if (event.target === dialog) {
            dialog.close();
        }
    });

    let current;

    const show = async url => {
        current = url;
        title.textContent = url.split("/").pop();
        code.textContent = "Loading…";
        dialog.showModal();
        let content;
        try {
            const response = await fetch(url);
            if (!response.ok) {
                throw new Error(`HTTP status ${response.status}`);
            }
            content = highlight(format(await response.text()));
        } catch (error) {
            content = `The data cannot be loaded: ${error.message}`;
        }
        // another chart can have been selected in the meantime
        if (current === url) {
            code.replaceChildren(content);
            code.parentElement.scrollTop = 0;
        }
    };

    document.addEventListener("click", event => {
        const link = event.target.closest("a.show-data");
        // keep the usual ways to open a link in another tab or window
        if (link && !event.ctrlKey && !event.metaKey && !event.shiftKey && !event.altKey) {
            event.preventDefault();
            show(link.href);
        }
    });
})();
