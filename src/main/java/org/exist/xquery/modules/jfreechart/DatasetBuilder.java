/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.jfree.data.category.CategoryDataset;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.general.PieDataset;
import org.jfree.data.xy.DefaultXYZDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.data.xy.XYZDataset;

import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.namespace.QName;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.ToDoubleFunction;

/**
 * Builds JFreeChart datasets while reading chart data, in one pass.
 *
 * <p>All methods throw an {@link IllegalArgumentException} when the data does not have the expected structure.</p>
 */
final class DatasetBuilder {

    private static final String SERIES = "Series";
    private static final String ITEM = "Item";
    private static final String KEY = "Key";
    private static final String VALUE = "Value";
    private static final String X = "X";
    private static final String Y = "Y";
    private static final String Z = "Z";

    private final XMLStreamReader reader;

    private DatasetBuilder(final XMLStreamReader reader) {
        this.reader = reader;
    }

    static PieDataset<String> readPieDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final DefaultPieDataset<String> dataset = new DefaultPieDataset<>();

        builder.startDataset("PieDataset");
        while (builder.nextChild()) {
            if (ITEM.equals(reader.getLocalName())) {
                final Map<String, String> item = builder.readItem(KEY, VALUE);
                dataset.setValue(required(item, KEY), toNumber(required(item, VALUE)));
            } else {
                // other elements have always been ignored here
                builder.skipElement();
            }
        }
        return dataset;
    }

    static CategoryDataset readCategoryDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        builder.startDataset("CategoryDataset");
        while (builder.nextChild()) {
            final String series = builder.startSeries();
            while (builder.nextChild()) {
                final Map<String, String> item = builder.readItem(KEY, VALUE);
                dataset.addValue(toNumber(required(item, VALUE)), series, required(item, KEY));
            }
        }
        return dataset;
    }

    static XYDataset readXYDataset(final XMLStreamReader reader) throws XMLStreamException {
        return readXYDataset(reader, item -> requiredNumber(item, X));
    }

    /**
     * Read a XYDataset that has a xs:dateTime or xs:date for X. In the result X is the number of milliseconds since
     * 1970-01-01T00:00:00Z.
     *
     * @param timeZone Time zone for values that do not have one.
     */
    static XYDataset readTimeSeriesDataset(final XMLStreamReader reader, final TimeZone timeZone) throws XMLStreamException {
        final DatatypeFactory factory = DatatypeFactory.newDefaultInstance();
        return readXYDataset(reader, item -> toMillis(factory, required(item, X), timeZone));
    }

    private static XYDataset readXYDataset(final XMLStreamReader reader, final ToDoubleFunction<Map<String, String>> x)
            throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final XYSeriesCollection dataset = new XYSeriesCollection();

        builder.startDataset("XYDataset");
        while (builder.nextChild()) {
            final XYSeries series = new XYSeries(builder.startSeries());
            while (builder.nextChild()) {
                final Map<String, String> item = builder.readItem(X, Y);
                series.add(x.applyAsDouble(item), toNumber(item.get(Y)));
            }
            dataset.addSeries(series);
        }
        return dataset;
    }

    static XYZDataset readXYZDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final DefaultXYZDataset dataset = new DefaultXYZDataset();

        builder.startDataset("XYZDataset");
        while (builder.nextChild()) {
            final String series = builder.startSeries();
            final List<double[]> items = new ArrayList<>();
            while (builder.nextChild()) {
                final Map<String, String> item = builder.readItem(X, Y, Z);
                items.add(new double[]{requiredNumber(item, X), requiredNumber(item, Y), requiredNumber(item, Z)});
            }

            // JFreeChart needs an array for each of the dimensions
            final double[][] data = new double[3][items.size()];
            for (int i = 0; i < items.size(); i++) {
                for (int dimension = 0; dimension < data.length; dimension++) {
                    data[dimension][i] = items.get(i)[dimension];
                }
            }
            dataset.addSeries(series, data);
        }
        return dataset;
    }

    /**
     * Move to the start of the dataset element.
     */
    private void startDataset(final String name) throws XMLStreamException {
        int event;
        do {
            event = reader.next();
        } while (event != XMLStreamConstants.START_ELEMENT);
        expect(name);
    }

    private String startSeries() {
        expect(SERIES);
        final String name = reader.getAttributeValue(null, "name");
        if (name == null) {
            throw new IllegalArgumentException("Attribute 'name' is missing on <Series>.");
        }
        return name;
    }

    /**
     * Read the text of each of the child elements of an item.
     */
    private Map<String, String> readItem(final String... names) throws XMLStreamException {
        expect(ITEM);
        final Map<String, String> item = new HashMap<>();
        while (nextChild()) {
            expect(names);
            final String name = reader.getLocalName();
            item.put(name, readText(name));
        }
        return item;
    }

    private String readText(final String name) throws XMLStreamException {
        final StringBuilder text = new StringBuilder();
        while (true) {
            switch (reader.next()) {
                case XMLStreamConstants.CHARACTERS, XMLStreamConstants.CDATA, XMLStreamConstants.SPACE ->
                        text.append(reader.getText());
                case XMLStreamConstants.START_ELEMENT ->
                        throw new IllegalArgumentException("Unexpected element <" + reader.getLocalName() + "> in <" + name + ">.");
                case XMLStreamConstants.END_ELEMENT -> {
                    return text.toString();
                }
                default -> {
                    // attribute, comment or processing instruction
                }
            }
        }
    }

    /**
     * Move to the next child element of the current element.
     *
     * @return FALSE when the end of the current element has been reached.
     */
    private boolean nextChild() throws XMLStreamException {
        while (true) {
            switch (reader.next()) {
                case XMLStreamConstants.START_ELEMENT -> {
                    return true;
                }
                case XMLStreamConstants.END_ELEMENT -> {
                    return false;
                }
                default -> {
                    // white space, attribute, comment or processing instruction
                }
            }
        }
    }

    private void skipElement() throws XMLStreamException {
        while (nextChild()) {
            skipElement();
        }
    }

    private void expect(final String... names) {
        if (!List.of(names).contains(reader.getLocalName())) {
            throw new IllegalArgumentException("Expected <" + String.join("> or <", names) + "> in the chart data, but found <" + reader.getLocalName() + ">.");
        }
    }

    private static String required(final Map<String, String> item, final String name) {
        final String text = item.get(name);
        if (text == null) {
            throw new IllegalArgumentException("Element <" + name + "> is missing in <Item>.");
        }
        return text;
    }

    private static double requiredNumber(final Map<String, String> item, final String name) {
        final String text = required(item, name);
        final Double number = toNumber(text);
        if (number == null) {
            throw new IllegalArgumentException("Value '" + text + "' of <" + name + "> is not a number.");
        }
        return number;
    }

    private static long toMillis(final DatatypeFactory factory, final String text, final TimeZone timeZone) {
        try {
            final XMLGregorianCalendar calendar = factory.newXMLGregorianCalendar(text.strip());
            final QName type = calendar.getXMLSchemaType();
            if (DatatypeConstants.DATETIME.equals(type) || DatatypeConstants.DATE.equals(type)) {
                final boolean hasTimeZone = calendar.getTimezone() != DatatypeConstants.FIELD_UNDEFINED;
                return calendar.toGregorianCalendar(hasTimeZone ? null : timeZone, null, null).getTimeInMillis();
            }
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            // reported below
        }
        throw new IllegalArgumentException("Value '" + text + "' of <" + X + "> is not a xs:dateTime or xs:date.");
    }

    /**
     * Convert text to a number.
     *
     * @return The number, or NULL (no value, for JFreeChart) when there is none.
     */
    private static Double toNumber(final String text) {
        if (text == null) {
            return null;
        }
        try {
            final Double number = Double.valueOf(text);
            return number.isNaN() ? null : number;
        } catch (final NumberFormatException ex) {
            return null;
        }
    }
}
