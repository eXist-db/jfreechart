/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.exist;

import org.exist.xquery.XPathException;
import org.exist.xquery.functions.array.ArrayType;
import org.exist.xquery.functions.map.AbstractMapType;
import org.exist.xquery.value.AtomicValue;
import org.exist.xquery.value.Item;
import org.exist.xquery.value.Sequence;
import org.exist.xquery.value.SequenceIterator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Converts an XQuery map to a Java map.
 */
public final class MapReader {

    private MapReader() {
    }

    /**
     * Convert a map, including the maps that it contains.
     *
     * @param map The XQuery map.
     * @return The values by key. Each value is a list, because it is a sequence in XQuery. The items are maps, or the
     * text of numbers, booleans, nodes, etc. The members of an array are added to the list.
     * @throws XPathException A value cannot be converted to text.
     */
    public static Map<String, Object> read(final AbstractMapType map) throws XPathException {
        final Map<String, Object> result = new LinkedHashMap<>();
        for (final SequenceIterator keys = map.keys().iterate(); keys.hasNext(); ) {
            final AtomicValue key = (AtomicValue) keys.nextItem();
            result.put(key.getStringValue(), readSequence(map.get(key)));
        }
        return result;
    }

    private static List<Object> readSequence(final Sequence sequence) throws XPathException {
        final List<Object> result = new ArrayList<>();
        for (final SequenceIterator items = ArrayType.flatten(sequence).iterate(); items.hasNext(); ) {
            final Item item = items.nextItem();
            result.add(item instanceof AbstractMapType ? read((AbstractMapType) item) : item.atomize().getStringValue());
        }
        return result;
    }
}
