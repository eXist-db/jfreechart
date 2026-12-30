/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.exist.dom.memtree.DocumentImpl;
import org.exist.dom.memtree.InMemoryXMLStreamReader;
import org.exist.dom.memtree.NodeImpl;
import org.exist.dom.persistent.NodeHandle;
import org.exist.storage.DBBroker;
import org.exist.xquery.value.NodeValue;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.IOException;

/**
 * Gives access to the content of eXist-db nodes, without serializing the nodes to text and parsing the result.
 */
final class NodeReader {

    private NodeReader() {
    }

    /**
     * Read a node, being an element or a document, directly from the database or from memory.
     *
     * <p>The reader is only valid until the broker is used to read another node. It must not be closed, as the
     * broker reuses it.</p>
     *
     * @param broker Database broker, used for nodes that are stored in the database.
     * @param value  The node.
     * @return Reader, positioned before the (document) element.
     * @throws IllegalArgumentException The node is not an element, or a document that has an element.
     */
    static XMLStreamReader open(final DBBroker broker, final NodeValue value) throws IOException, XMLStreamException {
        if (value.getImplementationType() == NodeValue.PERSISTENT_NODE) {
            return broker.getXMLStreamReader((NodeHandle) getElement(value.getNode()), true);
        }
        return openInMemory((NodeImpl<?>) value.getNode());
    }

    private static XMLStreamReader openInMemory(final NodeImpl<?> node) {
        final boolean isDocument = node instanceof DocumentImpl;
        final DocumentImpl document = isDocument ? (DocumentImpl) node : node.getOwnerDocument();

        if (!document.hasReferenceNodes()) {
            return new InMemoryXMLStreamReader(document, (NodeImpl<?>) getElement(node));
        }

        // Nodes from the database that are used in a constructed node are stored as reference, which the reader does
        // not follow. This makes a copy that includes these nodes, and starts with the given node.
        final DocumentImpl expanded = document.expandRefs(isDocument ? null : (NodeImpl<?>) getElement(node));
        return new InMemoryXMLStreamReader(expanded, (NodeImpl<?>) getElement(expanded));
    }

    private static Element getElement(final Node node) {
        final Node element = node instanceof final Document document ? document.getDocumentElement() : node;
        if (element instanceof final Element result) {
            return result;
        }
        throw new IllegalArgumentException("The chart data must be an element, or a document that contains an element.");
    }
}
