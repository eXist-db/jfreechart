/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.chart;

import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.InMemoryNodes;
import org.exist.xquery.modules.jfreechart.config.Colour;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.data.DatasetBuilder;
import org.exist.xquery.modules.jfreechart.exist.NodeReader;
import org.exist.xquery.modules.jfreechart.render.RendererFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.MeterPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.PolarPlot;
import org.jfree.chart.plot.ThermometerPlot;
import org.jfree.chart.plot.WaferMapPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.plot.dial.DialPlot;
import org.jfree.chart.renderer.xy.CandlestickRenderer;
import org.jfree.chart.renderer.xy.DeviationRenderer;
import org.jfree.chart.renderer.xy.XYBlockRenderer;
import org.jfree.data.Range;
import org.jfree.data.category.IntervalCategoryDataset;
import org.jfree.data.flow.FlowDataset;
import org.jfree.data.gantt.TaskSeriesCollection;
import org.jfree.data.statistics.BoxAndWhiskerCategoryDataset;
import org.jfree.data.statistics.StatisticalCategoryDataset;
import org.jfree.data.xy.IntervalXYDataset;
import org.jfree.data.xy.OHLCDataset;
import org.jfree.data.xy.TableXYDataset;
import org.jfree.data.xy.WindDataset;
import org.junit.Test;

import javax.xml.stream.XMLStreamReader;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Tests the data and the configuration of the chart types that have their own dataset or settings.
 */
public class AdditionalChartsTest {

    private static final TimeZone AMSTERDAM = TimeZone.getTimeZone("Europe/Amsterdam");

    private static final String PRICES = """
            <OHLCDataset><Series name="s">
                <Item><X>2026-12-02</X><Open>3</Open><High>6</High><Low>2</Low><Close>5</Close>%s</Item>
                <Item><X>2026-12-01</X><Open>1</Open><High>4</High><Low>0</Low><Close>3</Close></Item>
            </Series></OHLCDataset>""";

    // ---- datasets

    @Test
    public void pricesAreSortedByDate() throws Exception {
        final OHLCDataset dataset = DatasetBuilder.readOHLCDataset(read(PRICES.formatted("<Volume>7</Volume>")), AMSTERDAM);

        assertEquals(2, dataset.getItemCount(0));
        assertEquals(millis("2026-11-30T23:00:00Z"), dataset.getXValue(0, 0), 0);
        assertEquals(0, dataset.getVolumeValue(0, 0), 0);
        assertEquals(3, dataset.getOpenValue(0, 1), 0);
        assertEquals(6, dataset.getHighValue(0, 1), 0);
        assertEquals(2, dataset.getLowValue(0, 1), 0);
        assertEquals(5, dataset.getCloseValue(0, 1), 0);
        assertEquals(7, dataset.getVolumeValue(0, 1), 0);
    }

    @Test
    public void wind() throws Exception {
        final WindDataset dataset = DatasetBuilder.readWindDataset(read("""
                <WindDataset><Series name="a"/><Series name="b">
                    <Item><X>2026-12-01T10:00:00Z</X><Direction>9</Direction><Force>4.5</Force></Item>
                </Series></WindDataset>"""), AMSTERDAM);

        assertEquals(0, dataset.getItemCount(0));
        assertEquals("b", dataset.getSeriesKey(1));
        assertEquals(millis("2026-12-01T10:00:00Z"), dataset.getXValue(1, 0), 0);
        assertEquals(9.0, dataset.getWindDirection(1, 0));
        assertEquals(4.5, dataset.getWindForce(1, 0));
    }

    @Test
    public void tasks() throws Exception {
        final TaskSeriesCollection dataset = DatasetBuilder.readTaskDataset(read("""
                <TaskDataset><Series name="s">
                    <Item><Key>a</Key><Start>2026-12-01</Start><End>2026-12-03T12:00:00Z</End><PercentComplete>25</PercentComplete></Item>
                    <Item><Key>b</Key><Start>2026-12-01</Start><End>2026-12-01</End></Item>
                </Series></TaskDataset>"""), AMSTERDAM);

        assertEquals(List.of("a", "b"), dataset.getColumnKeys());
        assertEquals(millis("2026-11-30T23:00:00Z"), dataset.getStartValue("s", "a"));
        assertEquals(millis("2026-12-03T12:00:00Z"), dataset.getEndValue("s", "a"));
        assertEquals(0.25, dataset.getPercentComplete("s", "a"));
        assertNull(dataset.getPercentComplete("s", "b"));
    }

    @Test
    public void histogramBinsAreTheSameForAllSeries() throws Exception {
        final IntervalXYDataset dataset = DatasetBuilder.readHistogramDataset(read("""
                <HistogramDataset>
                    <Series name="a"><Value>0</Value><Value>1</Value><Value>4</Value></Series>
                    <Series name="b"><Value>10</Value></Series>
                </HistogramDataset>"""), 5);

        for (int series = 0; series < 2; series++) {
            assertEquals(5, dataset.getItemCount(series));
            assertEquals(0, dataset.getStartXValue(series, 0), 0);
            assertEquals(2, dataset.getEndXValue(series, 0), 0);
            assertEquals(10, dataset.getEndXValue(series, 4), 0);
        }
        assertEquals(2, dataset.getYValue(0, 0), 0);
        assertEquals(1, dataset.getYValue(0, 2), 0);
        assertEquals(1, dataset.getYValue(1, 4), 0);
    }

    @Test
    public void histogramOfEqualValues() throws Exception {
        final IntervalXYDataset dataset = DatasetBuilder.readHistogramDataset(read(
                "<HistogramDataset><Series name='a'><Value>3</Value><Value>3</Value></Series></HistogramDataset>"), 1);

        assertEquals(2, dataset.getYValue(0, 0), 0);
        assertEquals(2.5, dataset.getStartXValue(0, 0), 0);
        assertEquals(3.5, dataset.getEndXValue(0, 0), 0);
    }

    @Test
    public void boxAndWhiskerStatistics() throws Exception {
        final BoxAndWhiskerCategoryDataset dataset = DatasetBuilder.readBoxAndWhiskerDataset(read("""
                <BoxAndWhiskerDataset><Series name="s"><Item>
                    <Value>5</Value><Value>1</Value><Key>k</Key><Value>3</Value><Value>2</Value><Value>9</Value>
                </Item></Series></BoxAndWhiskerDataset>"""));

        assertEquals(4.0, dataset.getMeanValue("s", "k"));
        assertEquals(3.0, dataset.getMedianValue("s", "k"));
        assertEquals(2.0, dataset.getQ1Value("s", "k"));
        assertEquals(5.0, dataset.getQ3Value("s", "k"));
    }

    @Test
    public void stackedValuesHaveTheSameX() throws Exception {
        final TableXYDataset dataset = DatasetBuilder.readTableXYDataset(read("""
                <XYDataset>
                    <Series name="a"><Item><X>1</X><Y>10</Y></Item><Item><X>3</X><Y>30</Y></Item></Series>
                    <Series name="b"><Item><X>2</X><Y>20</Y></Item></Series>
                </XYDataset>"""));

        assertEquals(3, dataset.getItemCount());
        assertEquals(10.0, dataset.getY(0, 0));
        assertNull(dataset.getY(0, 1));
        assertEquals(20.0, dataset.getY(1, 1));
    }

    @Test
    public void flowsCanBeInAnyOrder() throws Exception {
        final FlowDataset<String> dataset = DatasetBuilder.readFlowDataset(read("""
                <FlowDataset>
                    <Item><Stage>1</Stage><Source>b</Source><Destination>c</Destination><Value>4</Value></Item>
                    <Item><Source>a</Source><Destination>b</Destination><Value>5</Value></Item>
                </FlowDataset>"""));

        assertEquals(2, dataset.getStageCount());
        assertEquals(5.0, dataset.getFlow(0, "a", "b"));
        assertEquals(4.0, dataset.getFlow(1, "b", "c"));
    }

    @Test
    public void invalidData() {
        final String price = "<Item><X>2026-12-01</X><Open>1</Open><High>4</High><Low>0</Low></Item>";
        assertInvalid("Element <Close> is missing in <Item>.", "HighLowChart",
                "<OHLCDataset><Series name='s'>" + price + "</Series></OHLCDataset>");
        assertInvalid("Only one <Series> is supported in <OHLCDataset>.", "CandlestickChart",
                "<OHLCDataset><Series name='a'/><Series name='b'/></OHLCDataset>");
        assertInvalid("Element <Series> is missing in <OHLCDataset>.", "CandlestickChart", "<OHLCDataset/>");
        assertInvalid("Value 'today' of <X> is not a xs:dateTime or xs:date.", "WindPlot",
                "<WindDataset><Series name='s'><Item><X>today</X></Item></Series></WindDataset>");
        assertInvalid("Value '1' of <End> is not a xs:dateTime or xs:date.", "GanttChart", task("2026-12-01", "1"));
        assertInvalid("The <End> of task 'k' is before the <Start>.", "GanttChart", task("2026-12-02", "2026-12-01"));
        assertInvalid("There is no <Value> in <HistogramDataset>.", "Histogram",
                "<HistogramDataset><Series name='s'/></HistogramDataset>");
        assertInvalid("Value 'x' of <Value> is not a number.", "Histogram",
                "<HistogramDataset><Series name='s'><Value>x</Value></Series></HistogramDataset>");
        assertInvalid("Element <Value> is missing in <Item>.", "BoxAndWhiskerChart",
                "<BoxAndWhiskerDataset><Series name='s'><Item><Key>k</Key></Item></Series></BoxAndWhiskerDataset>");
        assertInvalid("Value '1.0' of <X> is used more than once in <Series> 's'.", "StackedXYAreaChart",
                "<XYDataset><Series name='s'><Item><X>1</X><Y>1</Y></Item><Item><X>1</X><Y>2</Y></Item></Series></XYDataset>");
        assertInvalid("The XYDifferenceChart needs one or two <Series>, but found 0.", "XYDifferenceChart", "<XYDataset/>");
        for (final String values : new String[]{"", "<Value>1</Value><Value>2</Value>"}) {
            assertInvalid("Expected one <Value> in <ValueDataset>.", "DialChart", "<ValueDataset>" + values + "</ValueDataset>");
        }
        assertInvalid("There is no <Item> for <Stage> 0.", "FlowChart", flow("1", "1"));
        assertInvalid("Value '0.5' of <Stage> is not a whole number of 0 or more.", "FlowChart", flow("0.5", "1"));
        assertInvalid("Value '-1' of <Value> is negative.", "FlowChart", flow("0", "-1"));
        assertInvalid("Element <Item> is missing in <FlowDataset>.", "FlowChart", "<FlowDataset/>");
    }

    // ---- charts

    @Test
    public void volumeIsOnlyDrawnWhenThereIsOne() throws Exception {
        final JFreeChart with = createChart("CandlestickChart", Map.of(), PRICES.formatted("<Volume>7</Volume>"));
        assertTrue(((CandlestickRenderer) with.getXYPlot().getRenderer()).getDrawVolume());

        final JFreeChart without = createChart("CandlestickChart", Map.of(), PRICES.formatted(""));
        assertFalse(((CandlestickRenderer) without.getXYPlot().getRenderer()).getDrawVolume());
        render(without);
    }

    @Test
    public void ganttChartHasATimeAxis() throws Exception {
        final CategoryPlot plot = createExample("GanttChart", "taskdata.xml", Map.of("timeZone", "Europe/Amsterdam", "dateFormat", "yyyy",
                "seriesColors", List.of("red", "blue"), "timeAxisLabel", "When", "timeAxisColor", "red", "categoryAxisLabel", "What", "orientation", "Vertical")).getCategoryPlot();
        final DateAxis axis = (DateAxis) plot.getRangeAxis();

        assertEquals("When", axis.getLabel());
        assertEquals(Color.RED, axis.getLabelPaint());
        assertEquals("Europe/Amsterdam", axis.getTimeZone().getID());
        assertEquals("What", plot.getDomainAxis().getLabel());
        assertEquals(Color.BLUE, plot.getRenderer().getSeriesPaint(1));
        assertEquals(PlotOrientation.HORIZONTAL, plot.getOrientation());
    }

    @Test
    public void stepChartHasNumbers() throws Exception {
        final XYPlot plot = createExample("XYStepChart", "stepdata.xml", Map.of("domainAxisLabel", "x")).getXYPlot();

        assertTrue(plot.getDomainAxis() instanceof NumberAxis);
        assertEquals("x", plot.getDomainAxis().getLabel());
        assertEquals(plot.getRangeAxis().getLabelFont(), plot.getDomainAxis().getLabelFont());
    }

    @Test
    public void deviationHasTheColorOfTheLine() throws Exception {
        final DeviationRenderer renderer = (DeviationRenderer) createExample("DeviationChart", "deviationdata.xml",
                Map.of("seriesColors", "red")).getXYPlot().getRenderer();

        assertEquals(Color.RED, renderer.getSeriesFillPaint(0));
        assertEquals(renderer.lookupSeriesPaint(1), renderer.getSeriesFillPaint(1));
    }

    @Test
    public void polarChartConfiguration() throws Exception {
        final PolarPlot plot = (PolarPlot) createExample("PolarChart", "polardata.xml",
                Map.of("seriesColors", "red", "rangeLowerBound", 1, "rangeUpperBound", 20, "domainGridlinesVisible", true)).getPlot();

        assertEquals(new Range(1, 20), plot.getAxis().getRange());
        assertTrue(plot.isAngleGridlinesVisible());
        assertFalse(plot.isRadiusGridlinesVisible());
    }

    @Test
    public void gaugeConfiguration() throws Exception {
        final Map<String, ?> options = Map.of("rangeLowerBound", -10, "rangeUpperBound", 50, "valueAxisLabel", "unit", "seriesColors", "blue");

        final MeterPlot meter = (MeterPlot) createExample("MeterChart", "valuedata.xml", options).getPlot();
        assertEquals(new Range(-10, 50), meter.getRange());
        assertEquals("unit", meter.getUnits());
        assertEquals(Color.BLUE, meter.getNeedlePaint());
        assertEquals(10, meter.getTickSize(), 0);

        final ThermometerPlot thermometer = (ThermometerPlot) createExample("ThermometerChart", "valuedata.xml", options).getPlot();
        assertEquals(new Range(-10, 50), thermometer.getRangeAxis().getRange());
        assertEquals(Color.BLUE, thermometer.getMercuryPaint());

        final DialPlot dial = (DialPlot) createExample("DialChart", "valuedata.xml", options).getPlot();
        assertEquals(63, dial.getValue(0), 0);
    }

    @Test
    public void gaugesWithUnusualRanges() throws Exception {
        for (final String chartType : List.of("DialChart", "MeterChart", "ThermometerChart")) {
            for (final String range : List.of("0 0.001", "0 1000000000", "-5 -1")) {
                final String[] bounds = range.split(" ");
                render(createExample(chartType, "valuedata.xml", Map.of("rangeLowerBound", bounds[0], "rangeUpperBound", bounds[1])));
            }
            assertThrows(IllegalArgumentException.class, () -> createExample(chartType, "valuedata.xml", Map.of("rangeLowerBound", 100)));
        }
    }

    @Test
    public void histogramBinsConfiguration() throws Exception {
        assertEquals(10, createExample("Histogram", "histogramdata.xml", Map.of()).getXYPlot().getDataset().getItemCount(0));
        assertEquals(3, createExample("Histogram", "histogramdata.xml", Map.of("histogramBins", 3))
                .getXYPlot().getDataset().getItemCount(0));
        for (final String bins : List.of("0", "-1", "x")) {
            assertThrows(XPathException.class, () -> createExample("Histogram", "histogramdata.xml", Map.of("histogramBins", bins)));
        }
    }

    @Test
    public void chartsWithLittleOrMissingData() throws Exception {
        final String missing = """
                <XYDataset><Series name="a">
                    <Item><X>1</X><Y>1</Y></Item><Item><X>2</X><Y/></Item><Item><X>3</X><Y>3</Y></Item>
                </Series></XYDataset>""";
        final String single = "<XYDataset><Series name='a'><Item><X>1</X><Y>1</Y></Item></Series></XYDataset>";
        final String none = "<XYDataset><Series name='a'/></XYDataset>";
        for (final String chartType : List.of("PolarChart", "StackedXYAreaChart", "XYDifferenceChart", "XYSplineChart", "XYStepAreaChart", "XYStepChart")) {
            for (final String data : List.of(missing, single, none)) {
                try {
                    render(createChart(chartType, Map.of(), data));
                } catch (final RuntimeException ex) {
                    throw new AssertionError(chartType + " with " + data, ex);
                }
            }
        }
        render(createChart("CandlestickChart", Map.of(), "<OHLCDataset><Series name='a'/></OHLCDataset>"));
        render(createChart("WindPlot", Map.of(), "<WindDataset/>"));
        render(createChart("GanttChart", Map.of(), "<TaskDataset/>"));
        render(createChart("BoxAndWhiskerChart", Map.of(), "<BoxAndWhiskerDataset/>"));
        render(createChart("DeviationChart", Map.of(), "<YIntervalDataset/>"));
    }

    @Test
    public void waferMapUsesAColorForEachValue() throws Exception {
        final WaferMapPlot plot = (WaferMapPlot) createChart("WaferMapChart", Map.of("seriesColors", List.of("red", "green", "blue")),
                wafer("-1 5 20", "0 5 10", "1 7 20")).getPlot();

        assertEquals(3, plot.getDataset().getMaxChipX());
        assertEquals(3, plot.getDataset().getMaxChipY());
        assertEquals(20.0, plot.getDataset().getChipValue(1, 0));
        assertEquals(20.0, plot.getDataset().getChipValue(3, 2));
        assertEquals(List.of("10", "20"), legend(plot));
        assertEquals(Color.RED, plot.getLegendItems().get(0).getFillPaint());
        assertEquals(Colour.getColor("green"), plot.getLegendItems().get(1).getFillPaint());
    }

    @Test
    public void waferMapUsesRangesForManyValues() throws Exception {
        final String data = wafer("1 1 0", "1 2 4", "2 1 5", "2 2 10");
        final JFreeChart chart = createChart("WaferMapChart", Map.of("seriesColors", List.of("red", "blue"), "legend", true), data);
        final WaferMapPlot plot = (WaferMapPlot) chart.getPlot();
        assertEquals(List.of("0 - 5", "5 - 10"), legend(plot));

        // the chips are in the middle 2 of 4 rows and columns, also when the area is a square
        for (final int width : new int[]{416, 600}) {
            final BufferedImage image = new BufferedImage(width, 408, BufferedImage.TYPE_INT_RGB);
            final Graphics2D graphics = image.createGraphics();
            plot.draw(graphics, new Rectangle2D.Double(0, 0, width, 408), null, null, null);
            graphics.dispose();
            final int center = width / 2;
            assertEquals(Color.RED, new Color(image.getRGB(center - 50, 254)));
            assertEquals(Color.RED, new Color(image.getRGB(center - 50, 154)));
            assertEquals(Color.BLUE, new Color(image.getRGB(center + 50, 254)));
            assertEquals(Color.BLUE, new Color(image.getRGB(center + 50, 154)));
            assertEquals(Color.WHITE, new Color(image.getRGB(center - 50, 54)));
            assertEquals(Color.WHITE, new Color(image.getRGB(center - 50, 354)));
        }
    }

    @Test
    public void waferMapHasDefaultColors() throws Exception {
        final WaferMapPlot plot = (WaferMapPlot) createChart("WaferMapChart", Map.of(), wafer("1 1 1", "2 1 2")).getPlot();
        assertEquals(new Color(198, 219, 239), plot.getLegendItems().get(0).getFillPaint());
        assertEquals(new Color(8, 48, 107), plot.getLegendItems().get(1).getFillPaint());

        render(createChart("WaferMapChart", Map.of("legend", true), wafer("1 1 1")));
        render(createChart("WaferMapChart", Map.of("legend", true), "<XYZDataset/>"));
    }

    @Test
    public void invalidWafers() {
        assertInvalid("The position of a chip must be a whole number, but found <X> 1.5 and <Y> 1.0.", "WaferMapChart", wafer("1.5 1 1"));
        assertInvalid("A wafer can have at most 1000 rows and columns of chips.", "WaferMapChart", wafer("1 1 1", "1 1001 1"));
        assertInvalid("There is more than one <Item> for the chip with <X> 1.0 and <Y> 2.0.", "WaferMapChart", wafer("1 2 1", "1 2 3"));
    }

    @Test
    public void deviations() throws Exception {
        final String data = """
                <StatisticalDataset>
                    <Series name="a"><Item><Key>k</Key><Value>10</Value><Deviation>4</Deviation></Item></Series>
                    <Series name="b"><Item><Key>l</Key><Value>20</Value><Deviation>0</Deviation></Item></Series>
                </StatisticalDataset>""";
        final StatisticalCategoryDataset dataset = DatasetBuilder.readStatisticalDataset(read(data));
        assertEquals(10.0, dataset.getMeanValue("a", "k"));
        assertEquals(4.0, dataset.getStdDevValue("a", "k"));
        assertNull(dataset.getMeanValue("b", "k"));

        for (final String chartType : List.of("StatisticalBarChart", "StatisticalLineChart")) {
            final JFreeChart chart = createChart(chartType, Map.of("rangeAutoRangeIncludesZero", false), data);
            final Range range = chart.getCategoryPlot().getRangeAxis().getRange();
            assertTrue(chartType + " " + range, range.contains(6) && range.contains(20));
            render(chart);
        }
    }

    @Test
    public void intervalsOfDifferentKeys() throws Exception {
        final String data = """
                <IntervalDataset>
                    <Series name="a"><Item><Key>k</Key><Low>-5</Low><High>3</High></Item></Series>
                    <Series name="b"><Item><Key>l</Key><Low>7</Low><High>7</High></Item></Series>
                </IntervalDataset>""";
        final IntervalCategoryDataset dataset = DatasetBuilder.readIntervalDataset(read(data));
        assertEquals(List.of("k", "l"), dataset.getColumnKeys());
        assertEquals(-5.0, dataset.getStartValue("a", "k"));
        assertEquals(3.0, dataset.getEndValue("a", "k"));
        assertNull(dataset.getStartValue("a", "l"));
        assertEquals(7.0, dataset.getEndValue("b", "l"));

        final JFreeChart chart = createChart("IntervalBarChart", Map.of(), data);
        final Range range = chart.getCategoryPlot().getRangeAxis().getRange();
        assertTrue(range.toString(), range.contains(-5) && range.contains(7));
        render(chart);
    }

    @Test
    public void xyIntervals() throws Exception {
        final String data = """
                <YIntervalDataset><Series name="s">
                    <Item><X>1</X><Y>5</Y><YLow>2</YLow><YHigh>6</YHigh></Item>
                    <Item><X>3</X><Y>5</Y><YLow>4</YLow><YHigh>9</YHigh></Item>
                    <Item><X>3.5</X><Y>5</Y><YLow>4</YLow><YHigh>8</YHigh></Item>
                </Series></YIntervalDataset>""";
        for (final String chartType : List.of("XYErrorChart", "XYIntervalBarChart")) {
            final XYPlot plot = createChart(chartType, Map.of("rangeAutoRangeIncludesZero", false), data).getXYPlot();
            final Range range = plot.getRangeAxis().getRange();
            assertTrue(chartType + " " + range, range.contains(2) && range.contains(9));
        }

        // the width of the bars is 80% of the smallest distance
        final IntervalXYDataset bars = (IntervalXYDataset) createChart("XYIntervalBarChart", Map.of(), data).getXYPlot().getDataset();
        assertEquals(0.8, bars.getStartXValue(0, 0), 1e-9);
        assertEquals(1.2, bars.getEndXValue(0, 0), 1e-9);
        assertEquals(4, bars.getStartYValue(0, 1), 0);
        assertEquals(9, bars.getEndYValue(0, 1), 0);
    }

    @Test
    public void heatMapColors() throws Exception {
        final String data = wafer("0 0 10", "2 0 20", "0 5 30");
        final XYPlot plot = createChart("HeatMapChart", Map.of("seriesColors", List.of("red", "lime", "blue")), data).getXYPlot();
        final XYBlockRenderer renderer = (XYBlockRenderer) plot.getRenderer();

        assertEquals(2, renderer.getBlockWidth(), 0);
        assertEquals(5, renderer.getBlockHeight(), 0);
        assertEquals(new Range(-1, 3), plot.getDomainAxis().getRange());
        assertEquals(new Range(-2.5, 7.5), plot.getRangeAxis().getRange());
        assertEquals(Color.RED, renderer.getPaintScale().getPaint(10));
        assertEquals(Colour.getColor("lime"), renderer.getPaintScale().getPaint(20));
        assertEquals(Color.BLUE, renderer.getPaintScale().getPaint(30));
        // half way
        assertEquals(new Color(128, 128, 0), renderer.getPaintScale().getPaint(15));
    }

    @Test
    public void heatMapWithLittleData() throws Exception {
        for (final String data : List.of(wafer("1 1 1"), wafer("1 1 1", "2 1 1"), "<XYZDataset/>")) {
            for (final Map<String, ?> options : List.of(Map.of("legend", true), Map.of("legend", true, "seriesColors", "red"))) {
                final JFreeChart chart = createChart("HeatMapChart", options, data);
                assertEquals(1, chart.getSubtitleCount());
                render(chart);
            }
        }
        assertEquals(0, createChart("HeatMapChart", Map.of(), wafer("1 1 1")).getSubtitleCount());
    }

    @Test
    public void emptyIntervals() throws Exception {
        render(createChart("StatisticalBarChart", Map.of(), "<StatisticalDataset/>"));
        render(createChart("StatisticalLineChart", Map.of(), "<StatisticalDataset/>"));
        render(createChart("IntervalBarChart", Map.of(), "<IntervalDataset/>"));
        render(createChart("IntervalBarChart", Map.of(), "<IntervalDataset><Series name='s'/></IntervalDataset>"));
        render(createChart("XYErrorChart", Map.of(), "<YIntervalDataset/>"));
        render(createChart("XYIntervalBarChart", Map.of(), "<YIntervalDataset/>"));
    }

    @Test
    public void invalidIntervals() {
        assertInvalid("Value '-1' of <Deviation> is negative.", "StatisticalBarChart",
                "<StatisticalDataset><Series name='s'><Item><Key>k</Key><Value>1</Value><Deviation>-1</Deviation></Item></Series></StatisticalDataset>");
        assertInvalid("Element <Deviation> is missing in <Item>.", "StatisticalLineChart",
                "<StatisticalDataset><Series name='s'><Item><Key>k</Key><Value>1</Value></Item></Series></StatisticalDataset>");
        assertInvalid("The <Low> value 2.0 is higher than the <High> value 1.0.", "IntervalBarChart",
                "<IntervalDataset><Series name='s'><Item><Key>k</Key><Low>2</Low><High>1</High></Item></Series></IntervalDataset>");
    }

    // ---- helpers

    private static String wafer(final String... chips) {
        final StringBuilder xml = new StringBuilder("<XYZDataset><Series name='s'>");
        for (final String chip : chips) {
            final String[] values = chip.split(" ");
            xml.append("<Item><X>").append(values[0]).append("</X><Y>").append(values[1]).append("</Y><Z>").append(values[2]).append("</Z></Item>");
        }
        return xml.append("</Series></XYZDataset>").toString();
    }

    private static List<String> legend(final WaferMapPlot plot) {
        final List<String> labels = new ArrayList<>();
        for (int i = 0; i < plot.getLegendItems().getItemCount(); i++) {
            labels.add(plot.getLegendItems().get(i).getLabel());
        }
        return labels;
    }

    private static String task(final String start, final String end) {
        return "<TaskDataset><Series name='s'><Item><Key>k</Key><Start>" + start + "</Start><End>" + end + "</End></Item></Series></TaskDataset>";
    }

    private static String flow(final String stage, final String value) {
        return "<FlowDataset><Item><Stage>" + stage + "</Stage><Source>a</Source><Destination>b</Destination><Value>" + value + "</Value></Item></FlowDataset>";
    }

    private static void assertInvalid(final String message, final String chartType, final String xml) {
        assertEquals(message, assertThrows(message, IllegalArgumentException.class, () -> createChart(chartType, Map.of(), xml)).getMessage());
    }

    private static JFreeChart createExample(final String chartType, final String file, final Map<String, ?> options) throws Exception {
        return createChart(chartType, options, NodeReader.open(null, InMemoryNodes.example(file)));
    }

    private static JFreeChart createChart(final String chartType, final Map<String, ?> options, final String xml) throws Exception {
        return createChart(chartType, options, read(xml));
    }

    private static JFreeChart createChart(final String chartType, final Map<String, ?> options, final XMLStreamReader reader) throws Exception {
        final Configuration config = new Configuration();
        config.parse(options);
        return JFreeChartFactory.createJFreeChart(chartType, config, reader);
    }

    private static void render(final JFreeChart chart) throws Exception {
        assertTrue(RendererFactory.getRenderer("png").render(chart, new Configuration()).size() > 0);
    }

    private static XMLStreamReader read(final String xml) throws Exception {
        return NodeReader.open(null, InMemoryNodes.parse(xml));
    }

    private static long millis(final String dateTime) {
        return Instant.parse(dateTime).toEpochMilli();
    }
}
