/*
 * SPDX-FileCopyrightText: 2027 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.exist;

import org.exist.dom.memtree.DocumentImpl;
import org.exist.dom.memtree.SAXAdapter;
import org.exist.util.serializer.DOMStreamer;
import org.exist.xquery.XQueryContext;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

/**
 * Creates nodes of eXist-db from the nodes of another DOM implementation, such as the one of Apache Batik.
 */
public final class NodeWriter {

    private NodeWriter() {
    }

    /**
     * Copy an element to a new document in memory, without serializing and parsing it.
     *
     * @param context Context of the query that uses the document.
     * @param element The element, that becomes the document element.
     * @return The document.
     */
    public static DocumentImpl toDocument(final XQueryContext context, final Element element) throws SAXException {
        // With a context, eXist-db changes the names of the elements when the query has a prefix for the namespace. Browsers
        // do not know an element like svg:rect in an HTML page, so the context is set after the elements are created.
        final SAXAdapter adapter = new SAXAdapter() {
            @Override
            public void characters(final char[] ch, final int start, final int length) throws SAXException {
                // Batik creates empty text nodes, these do not exist in XQuery
                if (length > 0) {
                    super.characters(ch, start, length);
                }
            }
        };
        new DOMStreamer(adapter, adapter).serialize(element, true);
        final DocumentImpl document = adapter.getDocument();
        document.setContext(context);
        return document;
    }
}
