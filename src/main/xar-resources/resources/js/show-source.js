/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 *
 * Shows the XML data, the query and the options of a chart in a popup window.
 *
 * Without this script the links just open the document.
 */
(() => {
    const MARKUP = /(<!--[\s\S]*?-->)|(<\?[\s\S]*?\?>)|(<!\[CDATA\[[\s\S]*?\]\]>)|(<\/?[^\s/>!?]+)((?:"[^"]*"|'[^']*'|[^>"'])*?)(\/?>)/g;
    const ATTRIBUTE = /([^\s=]+)(\s*=\s*)("[^"]*"|'[^']*')/g;

    // a variable, a number, or a name with an optional prefix
    const XQUERY = /(\$[\w.:-]+)|(\d+(?:\.\d+)?)|([A-Za-z_][\w.-]*(?::[A-Za-z_][\w.-]*)?)/y;
    const KEYWORDS = new Set(("and as ascending at by case catch declare default descending div else empty eq every except external "
        + "for function ge gt idiv if import in instance intersect is le let lt map array mod module namespace ne of option or "
        + "order return satisfies some switch then to treat try typeswitch union variable version where xquery").split(" "));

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
            append(parent, "source-name", match[1]);
            parent.append(match[2]);
            append(parent, "source-value", match[3]);
            end = match.index + match[0].length;
        }
        parent.append(text.slice(end));
    };

    /** Convert XML text to elements with a class for each kind of markup; the text itself does not change. */
    const highlightXml = xml => {
        const result = document.createDocumentFragment();
        let end = 0;
        for (const match of xml.matchAll(MARKUP)) {
            const [all, comment, instruction, cdata, tag, attributes, close] = match;
            result.append(xml.slice(end, match.index));
            append(result, "source-comment", comment);
            append(result, "source-comment", instruction);
            append(result, "source-value", cdata);
            if (tag) {
                append(result, "source-tag", tag);
                appendAttributes(result, attributes);
                append(result, "source-tag", close);
            }
            end = match.index + all.length;
        }
        result.append(xml.slice(end));
        return result;
    };

    /** Find the end of a comment, that can contain other comments. */
    const findCommentEnd = (text, start) => {
        const markers = /\(:|:\)/g;
        markers.lastIndex = start;
        let depth = 0;
        for (let marker = markers.exec(text); marker; marker = markers.exec(text)) {
            depth += marker[0] === "(:" ? 1 : -1;
            if (!depth) {
                return markers.lastIndex;
            }
        }
        return text.length;
    };

    /** Find the end of a string; a quote in the string is written twice, which reads as two strings. */
    const findStringEnd = (text, start) => {
        const end = text.indexOf(text[start], start + 1);
        return end < 0 ? text.length : end + 1;
    };

    /** Get the end and the class of the part of a query that starts at a position. */
    const readXQuery = (text, start) => {
        if (text.startsWith("(:", start)) {
            return [findCommentEnd(text, start), "source-comment"];
        }
        if (text[start] === '"' || text[start] === "'") {
            const end = findStringEnd(text, start);
            // the key of a map
            return [end, /^\s*:/.test(text.slice(end, end + 20)) ? "source-name" : "source-value"];
        }
        XQUERY.lastIndex = start;
        const match = XQUERY.exec(text);
        if (!match) {
            return [start + 1, ""];
        }
        const [all, variable, number, name] = match;
        const end = start + all.length;
        if (variable) {
            return [end, "source-variable"];
        }
        if (number) {
            return [end, "source-value"];
        }
        if (KEYWORDS.has(name)) {
            return [end, "source-keyword"];
        }
        return [end, text[end] === "(" ? "source-function" : ""];
    };

    /** Convert a query to elements with a class for each kind of code; the text itself does not change. */
    const highlightXQuery = text => {
        const result = document.createDocumentFragment();
        let position = 0;
        while (position < text.length) {
            const [end, className] = readXQuery(text, position);
            const part = text.slice(position, end);
            if (className) {
                append(result, className, part);
            } else {
                result.append(part);
            }
            position = end;
        }
        result.normalize();
        return result;
    };

    const createElement = (name, className, ...children) => {
        const element = document.createElement(name);
        element.className = className;
        element.append(...children);
        return element;
    };

    const createCode = content => createElement("pre", "p-3 mb-0", createElement("code", "", content));

    /** Write a value like in a query: a text has quotes, a number or boolean has not. */
    const quote = (value, type) => ["boolean", "integer", "number"].includes(type) ? value : `"${value}"`;

    /** Get the possible values of an option, or an example when there are many. */
    const describeExample = option => {
        const type = option.getAttribute("type");
        const above = option.getAttribute("above");
        const minimum = option.getAttribute("minimum");
        const values = type === "boolean" ? "true false" : option.getAttribute("values");
        if (values) {
            return values.split(" ").map(value => quote(value, type)).join(", ");
        }
        if (above) {
            return `more than ${above}`;
        }
        return minimum ? `${minimum} to ${option.getAttribute("maximum")}` : option.getAttribute("example");
    };

    /** Create a table with the options of a chart type. */
    const createOptions = (xml, chartType) => {
        const options = new DOMParser().parseFromString(xml, "application/xml").querySelectorAll("option");
        const rows = [];
        for (const option of options) {
            const charts = [...option.children].find(element => element.textContent.trim().split(/\s+/).includes(chartType));
            if (charts) {
                const value = charts.getAttribute("default");
                rows.push(createElement("tr", "",
                    createElement("td", "", createElement("code", "", option.getAttribute("name"))),
                    createElement("td", "", option.getAttribute("type")),
                    createElement("td", "text-break", createElement("code", "", describeExample(option))),
                    createElement("td", "", value === null ? "" : createElement("code", "", quote(value, option.getAttribute("type"))))));
            }
        }
        if (!rows.length) {
            throw new Error(`no options for ${chartType}`);
        }
        const titles = ["Name", "Type", "Example", "Default"].map(name => {
            const title = createElement("th", "", name);
            title.scope = "col";
            return title;
        });
        return createElement("table", "table table-sm mb-0",
            createElement("thead", "sticky-top", createElement("tr", "", ...titles)),
            createElement("tbody", "", ...rows));
    };

    const dialog = document.createElement("dialog");
    dialog.className = "source";
    dialog.setAttribute("aria-labelledby", "source-title");
    dialog.innerHTML = `
        <header class="d-flex gap-3 align-items-center justify-content-between p-3 border-bottom">
            <h2 id="source-title" class="h5 text-break mb-0"></h2>
            <button type="button" class="btn-close" aria-label="Close"></button>
        </header>
        <div class="source-content" tabindex="0"></div>`;
    document.body.append(dialog);

    const title = dialog.querySelector("h2");
    const body = dialog.querySelector(".source-content");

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
        const [name, chartType] = url.split("/").pop().split("#");
        title.textContent = chartType ? `Options of ${chartType}` : name;
        body.replaceChildren(createCode("Loading…"));
        dialog.showModal();
        let content;
        try {
            const response = await fetch(url);
            if (!response.ok) {
                throw new Error(`HTTP status ${response.status}`);
            }
            const text = await response.text();
            if (chartType) {
                content = createOptions(text, chartType);
            } else {
                content = createCode(name.endsWith(".xq") ? highlightXQuery(text) : highlightXml(format(text)));
            }
        } catch (error) {
            content = createCode(`This cannot be loaded: ${error.message}`);
        }
        // another chart can have been selected in the meantime
        if (current === url) {
            body.replaceChildren(content);
            body.scrollTop = 0;
        }
    };

    document.addEventListener("click", event => {
        const link = event.target.closest("a.show-source");
        // keep the usual ways to open a link in another tab or window
        if (link && !event.ctrlKey && !event.metaKey && !event.shiftKey && !event.altKey) {
            event.preventDefault();
            show(link.href);
        }
    });
})();
