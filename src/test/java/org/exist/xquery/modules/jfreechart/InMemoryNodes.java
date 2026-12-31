/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.exist.dom.memtree.SAXAdapter;
import org.exist.xquery.value.NodeValue;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;

import javax.xml.parsers.SAXParserFactory;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Creates eXist-db in-memory nodes, without a database.
 */
public final class InMemoryNodes {

    public static final Path EXAMPLES = Path.of("src/main/xar-resources/examples");

    private InMemoryNodes() {
    }

    public static NodeValue example(final String fileName) throws Exception {
        return parse(Files.readString(EXAMPLES.resolve(fileName)));
    }

    public static NodeValue parse(final String xml) throws Exception {
        final SAXParserFactory factory = SAXParserFactory.newInstance();
        factory.setNamespaceAware(true);
        final XMLReader reader = factory.newSAXParser().getXMLReader();
        final SAXAdapter adapter = new SAXAdapter();
        reader.setContentHandler(adapter);
        reader.setProperty("http://xml.org/sax/properties/lexical-handler", adapter);
        reader.parse(new InputSource(new StringReader(xml)));
        return adapter.getDocument();
    }
}
