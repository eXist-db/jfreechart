/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.exist;

import org.exist.dom.persistent.NodeHandle;
import org.exist.storage.DBBroker;
import org.exist.xquery.value.Type;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

/**
 * The differences between eXist-db 6 and 7, so that one JAR works with both versions.
 */
public final class ExistCompatibility {

    // The numbers and some of the names of the types are different. The compiler copies the value of a constant, so
    // using the constants of Type directly gives the wrong types in the version that is not used for compiling.
    public static final int STRING = getType("STRING");
    public static final int NODE = getType("NODE");
    public static final int BASE64_BINARY = getType("BASE64_BINARY");
    public static final int MAP = getType("MAP_ITEM", "MAP");
    public static final int EMPTY_SEQUENCE = getType("EMPTY_SEQUENCE", "EMPTY");

    private ExistCompatibility() {
    }

    /**
     * Get the number of a type.
     *
     * @param names Name in eXist-db 7, and the name in eXist-db 6 when that is different.
     */
    private static int getType(final String... names) {
        for (final String name : names) {
            try {
                return Type.class.getField(name).getInt(null);
            } catch (final NoSuchFieldException ex) {
                // try the next name
            } catch (final IllegalAccessException ex) {
                throw new IllegalStateException(ex);
            }
        }
        throw new IllegalStateException("Type " + String.join(" or ", names) + " does not exist in this version of eXist-db.");
    }

    /**
     * Read a node that is stored in the database.
     *
     * <p>DBBroker is a class in eXist-db 6 and an interface in eXist-db 7. A compiled call to a method only works for one
     * of these, so this uses reflection.</p>
     */
    static XMLStreamReader getXMLStreamReader(final DBBroker broker, final NodeHandle node) throws IOException, XMLStreamException {
        try {
            return (XMLStreamReader) DBBroker.class.getMethod("getXMLStreamReader", NodeHandle.class, boolean.class).invoke(broker, node, true);
        } catch (final InvocationTargetException ex) {
            final Throwable cause = ex.getCause();
            if (cause instanceof IOException) {
                throw (IOException) cause;
            } else if (cause instanceof XMLStreamException) {
                throw (XMLStreamException) cause;
            } else if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            } else if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw new IllegalStateException(cause);
        } catch (final ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
