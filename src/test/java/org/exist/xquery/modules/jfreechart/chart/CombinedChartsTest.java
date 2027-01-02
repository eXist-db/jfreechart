/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.chart;

import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.InMemoryNodes;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.data.DatasetBuilder;
import org.exist.xquery.modules.jfreechart.data.GroupedCategoryDataset;
import org.exist.xquery.modules.jfreechart.exist.NodeReader;
import org.exist.xquery.modules.jfreechart.render.RendererFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.SubCategoryAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.CombinedDomainCategoryPlot;
import org.jfree.chart.plot.CombinedDomainXYPlot;
import org.jfree.chart.plot.CombinedRangeCategoryPlot;
import org.jfree.chart.plot.CombinedRangeXYPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.Range;
import org.jfree.data.statistics.BoxAndWhiskerXYDataset;
import org.jfree.data.xy.IntervalXYDataset;
import org.jfree.data.xy.VectorXYDataset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests charts with several datasets, and the charts that only differ in the way that the data is drawn.
 */
class CombinedChartsTest {

    private static final String XY = "<XYDataset><Series name='%s'><Item><X>%s</X><Y>%s</Y></Item><Item><X>%s</X><Y>%s</Y></Item></Series></XYDataset>";
    private static final String TWO_XY = combine(XY.formatted("a", 1, 10, 2, 20), XY.formatted("b", 5, 300, 6, 400));
    private static final String CATEGORY = "<CategoryDataset><Series name='%s'><Item><Key>k</Key><Value>%s</Value></Item></Series></CategoryDataset>";
    private static final String TWO_CATEGORY = combine(CATEGORY.formatted("a", 10), CATEGORY.formatted("b", 300));

    // ---- combined charts

    @Test
    void combinedDomain() throws Exception {
        final JFreeChart chart = createChart("CombinedDomainChart",
                Map.of("title", "t", "legend", true, "charts", List.of(Map.of("type", "XYLineChart", "weight", 3, "rangeAxisLabel", "first"), Map.of("type", "ScatterPlot"))), TWO_XY);
        final CombinedDomainXYPlot plot = (CombinedDomainXYPlot) chart.getPlot();
        final XYPlot first = plot.getSubplots().get(0);

        assertEquals("t", chart.getTitle().getText());
        assertEquals(2, plot.getSubplots().size());
        assertEquals("first", first.getRangeAxis().getLabel());
        assertEquals(3, first.getWeight());
        assertEquals(1, plot.getSubplots().get(1).getWeight());
        // the shared axis has the values of both charts
        assertTrue(plot.getDomainAxis().getRange().contains(1));
        assertTrue(plot.getDomainAxis().getRange().contains(6));
        assertEquals(2, plot.getLegendItems().getItemCount());
        render(chart);

        final JFreeChart categories = createChart("CombinedDomainChart",
                Map.of("charts", List.of(Map.of("type", "BarChart"), Map.of("type", "LineChart"))), TWO_CATEGORY);
        assertEquals(2, ((CombinedDomainCategoryPlot) categories.getPlot()).getSubplots().size());
        render(categories);
    }

    @Test
    void combinedRange() throws Exception {
        final JFreeChart chart = createChart("CombinedRangeChart",
                Map.of("charts", List.of(Map.of("type", "XYLineChart"), Map.of("type", "ScatterPlot", "weight", 2))), TWO_XY);
        final CombinedRangeXYPlot plot = (CombinedRangeXYPlot) chart.getPlot();
        assertTrue(plot.getRangeAxis().getRange().contains(10));
        assertTrue(plot.getRangeAxis().getRange().contains(400));
        render(chart);

        final JFreeChart categories = createChart("CombinedRangeChart",
                Map.of("charts", List.of(Map.of("type", "BarChart"), Map.of("type", "LineChart"))), TWO_CATEGORY);
        assertTrue(((CombinedRangeCategoryPlot) categories.getPlot()).getRangeAxis().getRange().contains(300));
        render(categories);
    }

    @Test
    void overlayWithOwnAxes() throws Exception {
        final XYPlot xy = createChart("OverlayChart",
                Map.of("charts", List.of(Map.of("type", "XYLineChart"), Map.of("type", "ScatterPlot"))), TWO_XY).getXYPlot();
        assertEquals(2, xy.getDatasetCount());
        assertNotSame(xy.getRangeAxisForDataset(0), xy.getRangeAxisForDataset(1));
        assertTrue(xy.getRangeAxis(0).getUpperBound() < 30);
        assertTrue(xy.getRangeAxis(1).getUpperBound() >= 400);
        assertTrue(xy.getDomainAxis().getRange().contains(6));

        final CategoryPlot category = createChart("OverlayChart",
                Map.of("charts", List.of(Map.of("type", "BarChart"), Map.of("type", "LineChart"))), TWO_CATEGORY).getCategoryPlot();
        assertInstanceOf(LineAndShapeRenderer.class, category.getRenderer(1));
        assertTrue(category.getRangeAxis(0).getUpperBound() < 30);
        assertTrue(category.getRangeAxis(1).getUpperBound() >= 300);
    }

    @Test
    void overlayWithSharedAxis() throws Exception {
        final JFreeChart chart = createChart("OverlayChart",
                Map.of("charts", List.of(Map.of("type", "XYLineChart"), Map.of("type", "ScatterPlot", "sharedRangeAxis", true))), TWO_XY);
        final XYPlot xy = chart.getXYPlot();
        assertEquals(1, xy.getRangeAxisCount());
        assertSame(xy.getRangeAxisForDataset(0), xy.getRangeAxisForDataset(1));
        assertTrue(xy.getRangeAxis().getRange().contains(400));
        render(chart);

        final JFreeChart categories = createChart("OverlayChart",
                Map.of("charts", List.of(Map.of("type", "BarChart"), Map.of("type", "LevelChart", "sharedRangeAxis", true))), TWO_CATEGORY);
        assertTrue(categories.getCategoryPlot().getRangeAxis().getRange().contains(300));
        render(categories);
    }

    @Test
    void invalidCombinations() {
        final Map<String, ?> two = Map.of("charts", List.of(Map.of("type", "XYLineChart"), Map.of("type", "XYLineChart")));
        assertInvalid("The configuration of a OverlayChart needs \"charts\", with a map for each of the datasets.", "OverlayChart", Map.of(), TWO_XY);
        assertInvalid("There are less datasets in <CombinedDataset> than the 2 that are needed.", "OverlayChart", two, combine(XY.formatted("a", 1, 1, 2, 2)));
        assertInvalid("There are more datasets in <CombinedDataset> than the 1 that are needed.", "OverlayChart",
                Map.of("charts", List.of(Map.of("type", "XYLineChart"))), TWO_XY);
        assertInvalid("Expected <PieDataset> in the chart data, but found <XYDataset>.", "OverlayChart",
                Map.of("charts", List.of(Map.of("type", "PieChart"))), TWO_XY);
        assertInvalid("A OverlayChart cannot be a part of another chart.", "CombinedDomainChart",
                Map.of("charts", List.of(Map.of("type", "OverlayChart"))), TWO_XY);
        assertInvalid("These chart types cannot be combined: XYLineChart, BarChart.", "CombinedDomainChart",
                Map.of("charts", List.of(Map.of("type", "XYLineChart"),
                        Map.of("type", "BarChart"))), combine(XY.formatted("a", 1, 1, 2, 2), CATEGORY.formatted("b", 1)));
        assertInvalid("Charts with dates cannot share an axis with charts that have numbers.", "CombinedDomainChart",
                Map.of("charts", List.of(Map.of("type", "XYLineChart"), Map.of("type", "TimeSeriesChart"))),
                combine(XY.formatted("a", 1, 1, 2, 2), XY.formatted("b", "2026-12-01", 1, "2026-12-02", 2)));

        for (final Map<String, ?> options : List.of(Map.of("charts", List.of(Map.of())),
                Map.of("charts", List.of(Map.of("type", "XYLineChart", "weight", 0))), Map.of("charts", List.of(Map.of("type", "XYLineChart", "weight", "x"))),
                Map.of("charts", List.of(Map.of("type", "XYLineChart", "unknown", 1))))) {
            assertThrows(XPathException.class, () -> createChart("OverlayChart", options, TWO_XY), options.toString());
        }
    }

    @Test
    void pieComparison() throws Exception {
        final String item = "<Item><Key>%s</Key><Value>%s</Value></Item>";
        final PiePlot<?> plot = (PiePlot<?>) createChart("PieComparisonChart", Map.of(), combine(
                "<PieDataset>" + item.formatted("up", 15) + item.formatted("down", 5) + item.formatted("same", 7) + item.formatted("added", 1) + "</PieDataset>",
                "<PieDataset>" + item.formatted("up", 10) + item.formatted("down", 10) + item.formatted("same", 7) + item.formatted("removed", 1) + "</PieDataset>"))
                .getPlot();

        assertEquals(List.of("up (+50%)", "down (-50%)", "same (+0%)", "added (new)"), plot.getDataset().getKeys());
        assertEquals(new Color(0, 160, 0), plot.getSectionPaint("up (+50%)"));
        assertEquals(new Color(210, 0, 0), plot.getSectionPaint("down (-50%)"));
        assertEquals(new Color(224, 224, 224), plot.getSectionPaint("same (+0%)"));
    }

    // ---- other charts

    @Test
    void groupsOfStackedBars() throws Exception {
        final String data = """
                <CategoryDataset>
                    <Series name="a" group="x"><Item><Key>k</Key><Value>10</Value></Item></Series>
                    <Series name="b" group="y"><Item><Key>k</Key><Value>25</Value></Item></Series>
                    <Series name="c" group="x"><Item><Key>k</Key><Value>20</Value></Item></Series>
                </CategoryDataset>""";
        final GroupedCategoryDataset dataset = DatasetBuilder.readGroupedCategoryDataset(NodeReader.open(null, InMemoryNodes.parse(data)));
        assertEquals(List.of("x", "y"), dataset.getGroups());
        assertEquals(List.of("x", "y"), dataset.createGroupMap().getGroups());
        assertEquals("x", dataset.createGroupMap().getGroup("c"));

        final CategoryPlot plot = createChart("GroupedStackedBarChart", Map.of(), data).getCategoryPlot();
        assertInstanceOf(SubCategoryAxis.class, plot.getDomainAxis());
        // the highest stack is 30, all values together are 55
        assertTrue(plot.getRangeAxis().getRange().contains(30));
        assertTrue(plot.getRangeAxis().getUpperBound() < 55);
        assertInvalid("Attribute 'group' is missing on <Series>.", "GroupedStackedBarChart", Map.of(), "<CategoryDataset><Series name='s'/></CategoryDataset>");
    }

    @Test
    void vectors() throws Exception {
        final String data = "<VectorDataset><Series name='s'><Item><X>1</X><Y>2</Y><DeltaX>3</DeltaX><DeltaY>-4</DeltaY></Item></Series></VectorDataset>";
        final XYPlot plot = createChart("VectorPlot", Map.of(), data).getXYPlot();
        assertEquals(3, ((VectorXYDataset) plot.getDataset()).getVectorXValue(0, 0));
        assertEquals(-4, ((VectorXYDataset) plot.getDataset()).getVectorYValue(0, 0));
        assertTrue(plot.getDomainAxis().getRange().contains(4));
        assertTrue(plot.getRangeAxis().getRange().contains(-2));
    }

    @Test
    void boxPlotsAreSortedByDate() throws Exception {
        final BoxAndWhiskerXYDataset dataset = DatasetBuilder.readBoxAndWhiskerXYDataset(NodeReader.open(null, InMemoryNodes.parse("""
                <BoxAndWhiskerXYDataset><Series name="s">
                    <Item><X>2026-12-02</X><Value>5</Value></Item>
                    <Item><X>2026-12-01</X><Value>1</Value><Value>2</Value><Value>6</Value></Item>
                </Series></BoxAndWhiskerXYDataset>""")), TimeZone.getTimeZone("UTC"));
        assertEquals(2, dataset.getItemCount(0));
        assertEquals(2.0, dataset.getMedianValue(0, 0));
        assertEquals(3.0, dataset.getMeanValue(0, 0));
        assertEquals(5.0, dataset.getMedianValue(0, 1));

        final String item = "<Item><X>2026-12-02</X><Value>5</Value></Item>";
        assertInvalid("Value '2026-12-02' of <X> is used more than once.", "XYBoxAndWhiskerChart", Map.of(),
                "<BoxAndWhiskerXYDataset><Series name='s'>" + item + item + "</Series></BoxAndWhiskerXYDataset>");
        assertInvalid("Only one <Series> is supported in <BoxAndWhiskerXYDataset>.", "XYBoxAndWhiskerChart", Map.of(),
                "<BoxAndWhiskerXYDataset><Series name='s'/><Series name='t'/></BoxAndWhiskerXYDataset>");
    }

    @Test
    void widthOfBars() throws Exception {
        for (final String chartType : List.of("ClusteredXYBarChart", "StackedXYBarChart")) {
            final IntervalXYDataset dataset = (IntervalXYDataset) createChart(chartType, Map.of(), XY.formatted("s", 10, 1, 20, 2)).getXYPlot().getDataset();
            assertEquals(8, dataset.getEndXValue(0, 0) - dataset.getStartXValue(0, 0), 1e-9, chartType);
        }
        final XYPlot plot = createChart("TimeSeriesBarChart", Map.of(), XY.formatted("s", "2026-12-01", 1, "2026-12-02", 2)).getXYPlot();
        final IntervalXYDataset dataset = (IntervalXYDataset) plot.getDataset();
        assertInstanceOf(DateAxis.class, plot.getDomainAxis());
        assertEquals(0.8 * 24 * 60 * 60 * 1000, dataset.getEndXValue(0, 0) - dataset.getStartXValue(0, 0), 1);
    }

    @Test
    void rangeOfIntervalBarsHasTheIntervals() throws Exception {
        final Range range = createChart("XYIntervalBarChart", Map.of(), """
                <YIntervalDataset><Series name="s">
                    <Item><X>1</X><Y>5</Y><YLow>-3</YLow><YHigh>90</YHigh></Item>
                </Series></YIntervalDataset>""").getXYPlot().getRangeAxis().getRange();
        assertTrue(range.contains(-3) && range.contains(90), range.toString());
    }

    @Test
    void cyclicAxis() throws Exception {
        final String data = XY.formatted("s", 0, 1, 30, 2);
        final JFreeChart chart = createChart("CyclicXYLineChart", Map.of("domainCyclePeriod", 24), data);
        assertEquals(24, chart.getXYPlot().getDomainAxis().getRange().getLength(), 1e-9);
        render(chart);

        assertInvalid("The CyclicXYLineChart needs a domainCyclePeriod in the configuration.", "CyclicXYLineChart", Map.of(), data);
        assertThrows(XPathException.class, () -> createChart("CyclicXYLineChart", Map.of("domainCyclePeriod", 0), data));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ClusteredXYBarChart", "FastScatterPlot", "SamplingXYLineChart", "StackedXYBarChart", "XYBezierChart"})
    void littleOrMissingNumbers(final String chartType) {
        for (final String data : List.of(
                "<XYDataset><Series name='s'><Item><X>1</X><Y>1</Y></Item><Item><X>2</X><Y/></Item><Item><X>3</X><Y>3</Y></Item></Series></XYDataset>",
                "<XYDataset><Series name='s'><Item><X>1</X><Y>1</Y></Item></Series></XYDataset>",
                "<XYDataset><Series name='s'/></XYDataset>", "<XYDataset/>")) {
            renderOrFail(chartType, data);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"CategoryStepChart", "LayeredBarChart", "LevelChart", "MinMaxChart"})
    void littleOrMissingCategories(final String chartType) {
        for (final String data : List.of("<CategoryDataset/>", CATEGORY.formatted("s", 1), CATEGORY.formatted("s", ""))) {
            renderOrFail(chartType, data);
        }
    }

    @ParameterizedTest
    @CsvSource({"GroupedStackedBarChart, <CategoryDataset/>", "CategoryScatterPlot, <BoxAndWhiskerDataset/>", "VectorPlot, <VectorDataset/>",
            "ColorScatterPlot, <XYZDataset/>", "DeviationStepChart, <YIntervalDataset/>",
            "XYBoxAndWhiskerChart, <BoxAndWhiskerXYDataset><Series name=\"s\"/></BoxAndWhiskerXYDataset>"})
    void chartsWithoutData(final String chartType, final String data) {
        renderOrFail(chartType, data);
    }

    // ---- helpers

    private static String combine(final String... datasets) {
        return "<CombinedDataset>" + String.join("\n<!-- next -->", datasets) + "</CombinedDataset>";
    }

    private static void renderOrFail(final String chartType, final String data) {
        assertDoesNotThrow(() -> render(createChart(chartType, Map.of("legend", true), data)), data);
    }

    private static void assertInvalid(final String message, final String chartType, final Map<String, ?> options, final String data) {
        assertEquals(message, assertThrows(IllegalArgumentException.class, () -> createChart(chartType, options, data), message).getMessage());
    }

    private static JFreeChart createChart(final String chartType, final Map<String, ?> options, final String data) throws Exception {
        final Configuration config = new Configuration();
        config.parse(options);
        return JFreeChartFactory.createJFreeChart(chartType, config, NodeReader.open(null, InMemoryNodes.parse(data)));
    }

    private static void render(final JFreeChart chart) throws Exception {
        assertTrue(RendererFactory.getRenderer("png").render(chart, new Configuration()).size() > 0);
    }
}
