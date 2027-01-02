/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.exist;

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
public final class NodeReader {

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
    public static XMLStreamReader open(final DBBroker broker, final NodeValue value) throws IOException, XMLStreamException {
        final Element element = getElement(value);
        if (value.getImplementationType() == NodeValue.PERSISTENT_NODE) {
            return ExistCompatibility.getXMLStreamReader(broker, (NodeHandle) element);
        }
        final NodeImpl<?> node = (NodeImpl<?>) element;
        return new InMemoryXMLStreamReader(node.getOwnerDocument(), node);
    }

    /**
     * Get the element of a node, being an element or a document.
     *
     * <p>Nodes from the database that are used in a constructed node are stored as reference. These are not usable as
     * regular nodes, so the result is a copy that includes the actual nodes when there are any.</p>
     *
     * @param value The node.
     * @return The node itself, or the element of the document.
     * @throws IllegalArgumentException The node is not an element, or a document that has an element.
     */
    static Element getElement(final NodeValue value) {
        final Node node = value.getNode();
        if (value.getImplementationType() == NodeValue.IN_MEMORY_NODE) {
            final boolean isDocument = node instanceof DocumentImpl;
            final DocumentImpl document = isDocument ? (DocumentImpl) node : ((NodeImpl<?>) node).getOwnerDocument();
            if (document.hasReferenceNodes()) {
                return toElement(document.expandRefs(isDocument ? null : (NodeImpl<?>) toElement(node)));
            }
        }
        return toElement(node);
    }

    private static Element toElement(final Node node) {
        final Node element = node instanceof Document ? ((Document) node).getDocumentElement() : node;
        if (element instanceof Element) {
            return (Element) element;
        }
        throw new IllegalArgumentException("Expected an element, or a document that contains an element.");
    }
}
