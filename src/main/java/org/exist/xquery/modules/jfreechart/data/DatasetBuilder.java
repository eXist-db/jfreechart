/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.data;

import org.exist.xquery.XPathException;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.category.DefaultIntervalCategoryDataset;
import org.jfree.data.category.IntervalCategoryDataset;
import org.jfree.data.flow.DefaultFlowDataset;
import org.jfree.data.flow.FlowDataset;
import org.jfree.data.gantt.Task;
import org.jfree.data.gantt.TaskSeries;
import org.jfree.data.gantt.TaskSeriesCollection;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.general.DefaultValueDataset;
import org.jfree.data.general.PieDataset;
import org.jfree.data.general.ValueDataset;
import org.jfree.data.statistics.BoxAndWhiskerCalculator;
import org.jfree.data.statistics.BoxAndWhiskerCategoryDataset;
import org.jfree.data.statistics.BoxAndWhiskerXYDataset;
import org.jfree.data.statistics.DefaultBoxAndWhiskerCategoryDataset;
import org.jfree.data.statistics.DefaultBoxAndWhiskerXYDataset;
import org.jfree.data.statistics.DefaultMultiValueCategoryDataset;
import org.jfree.data.statistics.DefaultStatisticalCategoryDataset;
import org.jfree.data.statistics.HistogramDataset;
import org.jfree.data.statistics.MultiValueCategoryDataset;
import org.jfree.data.statistics.StatisticalCategoryDataset;
import org.jfree.data.xy.DefaultOHLCDataset;
import org.jfree.data.xy.DefaultTableXYDataset;
import org.jfree.data.xy.DefaultWindDataset;
import org.jfree.data.xy.DefaultXYZDataset;
import org.jfree.data.xy.IntervalXYDataset;
import org.jfree.data.xy.OHLCDataItem;
import org.jfree.data.xy.OHLCDataset;
import org.jfree.data.xy.VectorSeries;
import org.jfree.data.xy.VectorSeriesCollection;
import org.jfree.data.xy.VectorXYDataset;
import org.jfree.data.xy.WindDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.data.xy.XYZDataset;
import org.jfree.data.xy.YIntervalSeries;
import org.jfree.data.xy.YIntervalSeriesCollection;
import org.jspecify.annotations.Nullable;

import javax.xml.XMLConstants;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.namespace.QName;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.util.StreamReaderDelegate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TimeZone;
import java.util.function.ToDoubleFunction;

/**
 * Builds JFreeChart datasets while reading chart data, in one pass.
 *
 * <p>All methods throw an {@link IllegalArgumentException} when the data does not have the expected structure.</p>
 */
public final class DatasetBuilder {

    private static final String SERIES = "Series";
    private static final String ITEM = "Item";
    private static final String KEY = "Key";
    private static final String VALUE = "Value";
    private static final String X = "X";
    private static final String Y = "Y";
    private static final String Z = "Z";
    private static final String DELTA_X = "DeltaX";
    private static final String DELTA_Y = "DeltaY";
    private static final String Y_LOW = "YLow";
    private static final String Y_HIGH = "YHigh";
    private static final String START = "Start";
    private static final String END = "End";
    private static final String PERCENT_COMPLETE = "PercentComplete";
    private static final String OPEN = "Open";
    private static final String HIGH = "High";
    private static final String LOW = "Low";
    private static final String CLOSE = "Close";
    private static final String VOLUME = "Volume";
    private static final String DIRECTION = "Direction";
    private static final String FORCE = "Force";
    private static final String DEVIATION = "Deviation";
    private static final String STAGE = "Stage";
    private static final String SOURCE = "Source";
    private static final String DESTINATION = "Destination";

    private final XMLStreamReader reader;

    private static final int MAX_FORCE = 1000;

    private DatasetBuilder(final XMLStreamReader reader) {
        this.reader = reader;
    }

    public static PieDataset<String> readPieDataset(final XMLStreamReader reader) throws XMLStreamException {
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

    public static CategoryDataset readCategoryDataset(final XMLStreamReader reader) throws XMLStreamException {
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

    /**
     * Read a CategoryDataset that has a group for each of the series.
     */
    public static GroupedCategoryDataset readGroupedCategoryDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final GroupedCategoryDataset dataset = new GroupedCategoryDataset();

        builder.startDataset("CategoryDataset");
        while (builder.nextChild()) {
            final String series = builder.startSeries();
            final String group = builder.getAttribute("group");
            if (group == null) {
                throw new IllegalArgumentException("Attribute 'group' is missing on <Series>.");
            }
            dataset.setGroup(series, group);
            while (builder.nextChild()) {
                final Map<String, String> item = builder.readItem(KEY, VALUE);
                dataset.addValue(toNumber(required(item, VALUE)), series, required(item, KEY));
            }
        }
        return dataset;
    }

    /**
     * Read a dataset for each of the readers, from a CombinedDataset.
     */
    public static void readCombinedDataset(final XMLStreamReader reader, final List<ChildReader> childReaders) throws XMLStreamException, XPathException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        builder.startDataset("CombinedDataset");
        for (final ChildReader childReader : childReaders) {
            if (!builder.nextChild()) {
                throw new IllegalArgumentException("There are less datasets in <CombinedDataset> than the " + childReaders.size() + " that are needed.");
            }
            childReader.read(new CurrentElementReader(reader));
        }
        if (builder.nextChild()) {
            throw new IllegalArgumentException("There are more datasets in <CombinedDataset> than the " + childReaders.size() + " that are needed.");
        }
    }

    /**
     * Reads a dataset completely.
     */
    public interface ChildReader {
        void read(XMLStreamReader reader) throws XMLStreamException, XPathException;
    }

    /**
     * Starts with the current element, instead of the next one.
     */
    private static final class CurrentElementReader extends StreamReaderDelegate {

        private boolean started = false;

        private CurrentElementReader(final XMLStreamReader reader) {
            super(reader);
        }

        @Override
        public int next() throws XMLStreamException {
            if (started) {
                return super.next();
            }
            started = true;
            return XMLStreamConstants.START_ELEMENT;
        }
    }

    /**
     * Read vectors that start at X and Y.
     */
    public static VectorXYDataset readVectorDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final VectorSeriesCollection dataset = new VectorSeriesCollection();

        builder.startDataset("VectorDataset");
        while (builder.nextChild()) {
            final VectorSeries series = new VectorSeries(builder.startSeries());
            while (builder.nextChild()) {
                final Map<String, String> item = builder.readItem(X, Y, DELTA_X, DELTA_Y);
                series.add(requiredNumber(item, X), requiredNumber(item, Y), requiredNumber(item, DELTA_X), requiredNumber(item, DELTA_Y));
            }
            dataset.addSeries(series);
        }
        return dataset;
    }

    public static XYDataset readXYDataset(final XMLStreamReader reader) throws XMLStreamException {
        return readXYDataset(reader, item -> requiredNumber(item, X));
    }

    /**
     * Read a XYDataset that has a xs:dateTime or xs:date for X. In the result X is the number of milliseconds since
     * 1970-01-01T00:00:00Z.
     *
     * @param timeZone Time zone for values that do not have one.
     */
    public static XYDataset readTimeSeriesDataset(final XMLStreamReader reader, final TimeZone timeZone) throws XMLStreamException {
        final Dates dates = new Dates(timeZone);
        return readXYDataset(reader, item -> dates.toMillis(item, X));
    }

    public static XYDataset readXYDataset(final XMLStreamReader reader, final ToDoubleFunction<Map<String, String>> x)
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

    public static XYZDataset readXYZDataset(final XMLStreamReader reader) throws XMLStreamException {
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
     * Read a XYDataset of which the values can be stacked. An X value can be used once in each of the series.
     */
    public static DefaultTableXYDataset readTableXYDataset(final XMLStreamReader reader) throws XMLStreamException {
        final XYSeriesCollection source = (XYSeriesCollection) readXYDataset(reader);
        final DefaultTableXYDataset dataset = new DefaultTableXYDataset();
        for (int i = 0; i < source.getSeriesCount(); i++) {
            final XYSeries sourceSeries = source.getSeries(i);
            final XYSeries series = new XYSeries(sourceSeries.getKey(), true, false);
            for (int j = 0; j < sourceSeries.getItemCount(); j++) {
                if (series.indexOf(sourceSeries.getX(j)) >= 0) {
                    throw new IllegalArgumentException("Value '" + sourceSeries.getX(j) + "' of <X> is used more than once in <Series> '" + series.getKey() + "'.");
                }
                series.add(sourceSeries.getX(j), sourceSeries.getY(j));
            }
            dataset.addSeries(series);
        }
        return dataset;
    }

    /**
     * Read Y values that have a lower and an upper limit.
     */
    public static IntervalXYDataset readYIntervalDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final YIntervalSeriesCollection dataset = new YIntervalSeriesCollection();

        builder.startDataset("YIntervalDataset");
        while (builder.nextChild()) {
            final YIntervalSeries series = new YIntervalSeries(builder.startSeries());
            while (builder.nextChild()) {
                final Map<String, String> item = builder.readItem(X, Y, Y_LOW, Y_HIGH);
                series.add(requiredNumber(item, X), requiredNumber(item, Y), requiredNumber(item, Y_LOW), requiredNumber(item, Y_HIGH));
            }
            dataset.addSeries(series);
        }
        return dataset;
    }

    /**
     * Read the open, high, low and close values of one series. The volume is optional.
     *
     * @param timeZone Time zone for dates that do not have one.
     */
    public static OHLCDataset readOHLCDataset(final XMLStreamReader reader, final TimeZone timeZone) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final Dates dates = new Dates(timeZone);

        builder.startDataset("OHLCDataset");
        if (!builder.nextChild()) {
            throw new IllegalArgumentException("Element <Series> is missing in <OHLCDataset>.");
        }
        final String series = builder.startSeries();
        final List<OHLCDataItem> items = new ArrayList<>();
        while (builder.nextChild()) {
            final Map<String, String> item = builder.readItem(X, OPEN, HIGH, LOW, CLOSE, VOLUME);
            items.add(new OHLCDataItem(new Date(dates.toMillis(item, X)),
                    requiredNumber(item, OPEN), requiredNumber(item, HIGH), requiredNumber(item, LOW), requiredNumber(item, CLOSE),
                    item.containsKey(VOLUME) ? requiredNumber(item, VOLUME) : 0));
        }
        if (builder.nextChild()) {
            throw new IllegalArgumentException("Only one <Series> is supported in <OHLCDataset>.");
        }

        final DefaultOHLCDataset dataset = new DefaultOHLCDataset(series, items.toArray(new OHLCDataItem[0]));
        dataset.sortDataByDate();
        return dataset;
    }

    /**
     * Read the direction and the force of the wind. JFreeChart uses the hours of a clock for the direction, 12 is north.
     *
     * @param timeZone Time zone for dates that do not have one.
     */
    public static WindDataset readWindDataset(final XMLStreamReader reader, final TimeZone timeZone) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final Dates dates = new Dates(timeZone);
        final List<String> names = new ArrayList<>();
        final List<Object[][]> data = new ArrayList<>();

        builder.startDataset("WindDataset");
        while (builder.nextChild()) {
            names.add(builder.startSeries());
            final List<Object[]> items = new ArrayList<>();
            while (builder.nextChild()) {
                final Map<String, String> item = builder.readItem(X, DIRECTION, FORCE);
                final long date = dates.toMillis(item, X);
                final double direction = requiredNumber(item, DIRECTION);
                final double force = requiredNumber(item, FORCE);
                // the force is the length of a line, see also ChartStyle.verifyAxes
                if (force < 0 || force > MAX_FORCE) {
                    throw new IllegalArgumentException("The <Force> must be 0 to " + MAX_FORCE + ".");
                }
                items.add(new Object[]{date, direction, force});
            }
            data.add(items.toArray(new Object[0][]));
        }
        return new DefaultWindDataset(names, data.toArray(new Object[0][][]));
    }

    /**
     * Read tasks that have a start and an end.
     *
     * @param timeZone Time zone for dates that do not have one.
     */
    public static TaskSeriesCollection readTaskDataset(final XMLStreamReader reader, final TimeZone timeZone) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final Dates dates = new Dates(timeZone);
        final TaskSeriesCollection dataset = new TaskSeriesCollection();

        builder.startDataset("TaskDataset");
        while (builder.nextChild()) {
            final TaskSeries series = new TaskSeries(builder.startSeries());
            while (builder.nextChild()) {
                final Map<String, String> item = builder.readItem(KEY, START, END, PERCENT_COMPLETE);
                final String key = required(item, KEY);
                if (series.get(key) != null) {
                    throw new IllegalArgumentException("Task '" + key + "' is used more than once in <Series> '" + series.getKey() + "'.");
                }
                final long start = dates.toMillis(item, START);
                final long end = dates.toMillis(item, END);
                if (start > end) {
                    throw new IllegalArgumentException("The <End> of task '" + key + "' is before the <Start>.");
                }
                final Task task = new Task(key, new Date(start), new Date(end));
                if (item.containsKey(PERCENT_COMPLETE)) {
                    // JFreeChart needs a fraction
                    task.setPercentComplete(requiredNumber(item, PERCENT_COMPLETE) / 100);
                }
                series.add(task);
            }
            dataset.add(series);
        }
        return dataset;
    }

    /**
     * Read values and count them in bins. The bins are the same for all series.
     */
    public static IntervalXYDataset readHistogramDataset(final XMLStreamReader reader, final int bins) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final Map<String, double[]> data = new LinkedHashMap<>();
        double minimum = Double.POSITIVE_INFINITY;
        double maximum = Double.NEGATIVE_INFINITY;

        builder.startDataset("HistogramDataset");
        while (builder.nextChild()) {
            final String series = builder.startSeries();
            final List<Double> values = new ArrayList<>();
            while (builder.nextChild()) {
                builder.expect(VALUE);
                final double value = builder.readNumber(VALUE);
                minimum = Math.min(minimum, value);
                maximum = Math.max(maximum, value);
                values.add(value);
            }
            if (data.put(series, values.stream().mapToDouble(Double::doubleValue).toArray()) != null) {
                throw new IllegalArgumentException("<Series> '" + series + "' is used more than once.");
            }
        }
        if (minimum > maximum) {
            throw new IllegalArgumentException("There is no <Value> in <HistogramDataset>.");
        }
        if (minimum == maximum) {
            // the bins need a width
            minimum -= 0.5;
            maximum += 0.5;
        }

        final HistogramDataset dataset = new HistogramDataset();
        for (final Map.Entry<String, double[]> series : data.entrySet()) {
            dataset.addSeries(series.getKey(), series.getValue(), bins, minimum, maximum);
        }
        return dataset;
    }

    /**
     * Read a list of values for each item, JFreeChart calculates the statistics.
     */
    public static BoxAndWhiskerCategoryDataset readBoxAndWhiskerDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DefaultBoxAndWhiskerCategoryDataset dataset = new DefaultBoxAndWhiskerCategoryDataset();
        readMultiValueItems(reader, dataset::add);
        return dataset;
    }

    /**
     * Read the same data as for a BoxAndWhiskerCategoryDataset, but keep the values.
     */
    public static MultiValueCategoryDataset readMultiValueDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DefaultMultiValueCategoryDataset dataset = new DefaultMultiValueCategoryDataset();
        readMultiValueItems(reader, dataset::add);
        return dataset;
    }

    private interface MultiValueConsumer {
        void add(List<Double> values, String series, String key);
    }

    private static void readMultiValueItems(final XMLStreamReader reader, final MultiValueConsumer consumer) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        builder.startDataset("BoxAndWhiskerDataset");
        while (builder.nextChild()) {
            final String series = builder.startSeries();
            while (builder.nextChild()) {
                final MultiValueItem item = builder.readMultiValueItem(KEY);
                consumer.add(item.values(), series, item.key());
            }
        }
    }

    /**
     * Read a list of values for each date, for one series.
     *
     * @param timeZone Time zone for dates that do not have one.
     */
    public static BoxAndWhiskerXYDataset readBoxAndWhiskerXYDataset(final XMLStreamReader reader, final TimeZone timeZone) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final Dates dates = new Dates(timeZone);
        final SortedMap<Long, List<Double>> items = new TreeMap<>();

        builder.startDataset("BoxAndWhiskerXYDataset");
        if (!builder.nextChild()) {
            throw new IllegalArgumentException("Element <Series> is missing in <BoxAndWhiskerXYDataset>.");
        }
        final DefaultBoxAndWhiskerXYDataset dataset = new DefaultBoxAndWhiskerXYDataset(builder.startSeries());
        while (builder.nextChild()) {
            final MultiValueItem item = builder.readMultiValueItem(X);
            if (items.put(dates.toMillis(Collections.singletonMap(X, item.key()), X), item.values()) != null) {
                throw new IllegalArgumentException("Value '" + item.key() + "' of <X> is used more than once.");
            }
        }
        if (builder.nextChild()) {
            throw new IllegalArgumentException("Only one <Series> is supported in <BoxAndWhiskerXYDataset>.");
        }
        items.forEach((date, values) -> dataset.add(new Date(date), BoxAndWhiskerCalculator.calculateBoxAndWhiskerStatistics(values)));
        return dataset;
    }

    private static final class MultiValueItem {
        private final String key;
        private final List<Double> values;

        MultiValueItem(final String key, final List<Double> values) {
            this.key = key;
            this.values = values;
        }

        private String key() {
            return key;
        }

        private List<Double> values() {
            return values;
        }
    }

    private MultiValueItem readMultiValueItem(final String keyName) throws XMLStreamException {
        expect(ITEM);
        String key = null;
        final List<Double> values = new ArrayList<>();
        while (nextChild()) {
            expect(keyName, VALUE);
            if (keyName.equals(reader.getLocalName())) {
                key = readText(keyName);
            } else {
                values.add(readNumber(VALUE));
            }
        }
        if (key == null || values.isEmpty()) {
            throw new IllegalArgumentException("Element <" + (key == null ? keyName : VALUE) + "> is missing in <Item>.");
        }
        return new MultiValueItem(key, values);
    }

    /**
     * Read values that have a deviation.
     */
    public static StatisticalCategoryDataset readStatisticalDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final DefaultStatisticalCategoryDataset dataset = new DefaultStatisticalCategoryDataset();

        builder.startDataset("StatisticalDataset");
        while (builder.nextChild()) {
            final String series = builder.startSeries();
            while (builder.nextChild()) {
                final Map<String, String> item = builder.readItem(KEY, VALUE, DEVIATION);
                final double deviation = requiredNumber(item, DEVIATION);
                if (deviation < 0) {
                    throw new IllegalArgumentException("Value '" + item.get(DEVIATION) + "' of <Deviation> is negative.");
                }
                dataset.add(requiredNumber(item, VALUE), deviation, series, required(item, KEY));
            }
        }
        return dataset;
    }

    /**
     * Read intervals that have a low and a high value.
     */
    public static IntervalCategoryDataset readIntervalDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final Map<String, Map<String, double[]>> data = new LinkedHashMap<>();
        final Set<String> keys = new LinkedHashSet<>();

        builder.startDataset("IntervalDataset");
        while (builder.nextChild()) {
            final Map<String, double[]> series = data.computeIfAbsent(builder.startSeries(), name -> new HashMap<>());
            while (builder.nextChild()) {
                final Map<String, String> item = builder.readItem(KEY, LOW, HIGH);
                final double low = requiredNumber(item, LOW);
                final double high = requiredNumber(item, HIGH);
                if (low > high) {
                    throw new IllegalArgumentException("The <Low> value " + low + " is higher than the <High> value " + high + ".");
                }
                final String key = required(item, KEY);
                keys.add(key);
                series.put(key, new double[]{low, high});
            }
        }

        // JFreeChart needs a value for each of the keys, NULL when there is none
        final Number[][] low = new Number[data.size()][keys.size()];
        final Number[][] high = new Number[data.size()][keys.size()];
        int row = 0;
        for (final Map<String, double[]> series : data.values()) {
            int column = 0;
            for (final String key : keys) {
                final double[] interval = series.get(key);
                if (interval != null) {
                    low[row][column] = interval[0];
                    high[row][column] = interval[1];
                }
                column++;
            }
            row++;
        }
        return new DefaultIntervalCategoryDataset(data.keySet().toArray(new String[0]), keys.toArray(new String[0]), low, high);
    }

    public static ValueDataset readValueDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        builder.startDataset("ValueDataset");
        final Double value = builder.nextChild() ? builder.readValue() : null;
        if (value == null || builder.nextChild()) {
            throw new IllegalArgumentException("Expected one <Value> in <ValueDataset>.");
        }
        return new DefaultValueDataset(value);
    }

    /**
     * Read flows from a source to a destination. The destinations of a stage are the sources of the next one; the first
     * stage is 0, which is also the default.
     */
    public static FlowDataset<String> readFlowDataset(final XMLStreamReader reader) throws XMLStreamException {
        final DatasetBuilder builder = new DatasetBuilder(reader);
        final List<Flow> flows = new ArrayList<>();

        builder.startDataset("FlowDataset");
        while (builder.nextChild()) {
            final Map<String, String> item = builder.readItem(STAGE, SOURCE, DESTINATION, VALUE);
            final double stage = item.containsKey(STAGE) ? requiredNumber(item, STAGE) : 0;
            final double value = requiredNumber(item, VALUE);
            if (stage < 0 || stage != (int) stage) {
                throw new IllegalArgumentException("Value '" + item.get(STAGE) + "' of <Stage> is not a whole number of 0 or more.");
            }
            if (value < 0) {
                throw new IllegalArgumentException("Value '" + item.get(VALUE) + "' of <Value> is negative.");
            }
            flows.add(new Flow((int) stage, required(item, SOURCE), required(item, DESTINATION), value));
        }
        if (flows.isEmpty()) {
            throw new IllegalArgumentException("Element <Item> is missing in <FlowDataset>.");
        }

        // JFreeChart needs the stages in order
        flows.sort(Comparator.comparingInt(Flow::stage));
        final DefaultFlowDataset<String> dataset = new DefaultFlowDataset<>();
        int nextStage = 0;
        for (final Flow flow : flows) {
            if (flow.stage() > nextStage) {
                throw new IllegalArgumentException("There is no <Item> for <Stage> " + nextStage + ".");
            }
            nextStage = flow.stage() + 1;
            dataset.setFlow(flow.stage(), flow.source(), flow.destination(), flow.value());
        }
        return dataset;
    }

    private static final class Flow {
        private final int stage;
        private final String source;
        private final String destination;
        private final double value;

        Flow(final int stage, final String source, final String destination, final double value) {
            this.stage = stage;
            this.source = source;
            this.destination = destination;
            this.value = value;
        }

        private int stage() {
            return stage;
        }

        private String source() {
            return source;
        }

        private String destination() {
            return destination;
        }

        private double value() {
            return value;
        }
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
        final String name = getAttribute("name");
        if (name == null) {
            throw new IllegalArgumentException("Attribute 'name' is missing on <Series>.");
        }
        return name;
    }

    private @Nullable String getAttribute(final String name) {
        // null, for any namespace, does not find an attribute of a stored document in eXist-db 6
        return reader.getAttributeValue(XMLConstants.NULL_NS_URI, name);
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

    private @Nullable Double readValue() throws XMLStreamException {
        expect(VALUE);
        return readNumber(VALUE);
    }

    private double readNumber(final String name) throws XMLStreamException {
        return requiredNumber(Collections.singletonMap(name, readText(name)), name);
    }

    private String readText(final String name) throws XMLStreamException {
        final StringBuilder text = new StringBuilder();
        while (true) {
            switch (reader.next()) {
                case XMLStreamConstants.CHARACTERS:
                case XMLStreamConstants.CDATA:
                case XMLStreamConstants.SPACE:
                    text.append(reader.getText());
                    break;
                case XMLStreamConstants.START_ELEMENT:
                    throw new IllegalArgumentException("Unexpected element <" + reader.getLocalName() + "> in <" + name + ">.");
                case XMLStreamConstants.END_ELEMENT:
                    return text.toString();
                default:
                    // attribute, comment or processing instruction
                    break;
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
                case XMLStreamConstants.START_ELEMENT:
                    return true;
                case XMLStreamConstants.END_ELEMENT:
                    return false;
                default:
                    // white space, attribute, comment or processing instruction
                    break;
            }
        }
    }

    private void skipElement() throws XMLStreamException {
        // not recursive, the depth of the data is not limited
        int depth = 1;
        while (depth > 0) {
            depth += nextChild() ? 1 : -1;
        }
    }

    private void expect(final String... names) {
        if (!Arrays.asList(names).contains(reader.getLocalName())) {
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

    /**
     * Convert a xs:dateTime or xs:date to the number of milliseconds since 1970-01-01T00:00:00Z.
     *
     * @param timeZone Time zone for a value that does not have one.
     * @return NULL when the text is not a date.
     */
    public static @Nullable Long parseDate(final String text, final TimeZone timeZone) {
        return new Dates(timeZone).parse(text);
    }

    /**
     * Converts xs:dateTime and xs:date values.
     */
    private static final class Dates {

        private final DatatypeFactory factory;
        private final TimeZone timeZone;

        /**
         * @param timeZone Time zone for values that do not have one.
         */
        private Dates(final TimeZone timeZone) {
            this.timeZone = timeZone;
            try {
                this.factory = DatatypeFactory.newInstance();
            } catch (final DatatypeConfigurationException ex) {
                throw new IllegalStateException(ex);
            }
        }

        /**
         * @return Number of milliseconds since 1970-01-01T00:00:00Z.
         */
        private long toMillis(final Map<String, String> item, final String name) {
            final String text = required(item, name);
            final Long millis = parse(text);
            if (millis == null) {
                throw new IllegalArgumentException("Value '" + text + "' of <" + name + "> is not a xs:dateTime or xs:date.");
            }
            return millis;
        }

        private @Nullable Long parse(final String text) {
            try {
                final XMLGregorianCalendar calendar = factory.newXMLGregorianCalendar(text.trim());
                final QName type = calendar.getXMLSchemaType();
                if (DatatypeConstants.DATETIME.equals(type) || DatatypeConstants.DATE.equals(type)) {
                    final boolean hasTimeZone = calendar.getTimezone() != DatatypeConstants.FIELD_UNDEFINED;
                    return calendar.toGregorianCalendar(hasTimeZone ? null : timeZone, null, null).getTimeInMillis();
                }
            } catch (final IllegalArgumentException | IllegalStateException ex) {
                // no date
            }
            return null;
        }
    }

    /**
     * Convert text to a number.
     *
     * @return The number, or NULL (no value, for JFreeChart) when there is none.
     */
    public static @Nullable Double toNumber(final @Nullable String text) {
        if (text == null) {
            return null;
        }
        try {
            final Double number = Double.valueOf(text);
            return number.isNaN() || number.isInfinite() ? null : number;
        } catch (final NumberFormatException ex) {
            return null;
        }
    }
}
