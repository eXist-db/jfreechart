/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.style;

import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.InMemoryNodes;
import org.exist.xquery.modules.jfreechart.chart.JFreeChartFactory;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.exist.NodeReader;
import org.exist.xquery.modules.jfreechart.render.RendererFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.LogarithmicAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.CombinedDomainXYPlot;
import org.jfree.chart.plot.IntervalMarker;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.RingPlot;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.title.LegendTitle;
import org.jfree.chart.title.TextTitle;
import org.jfree.chart.ui.Layer;
import org.jfree.chart.ui.RectangleEdge;
import org.jfree.data.xy.IntervalXYDataset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.awt.BasicStroke;
import java.awt.Color;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the options that are the same for many chart types.
 */
class ChartStyleTest {

    @Test
    void texts() throws Exception {
        final JFreeChart chart = createExample("BarChart", "salesdata.xml", Map.of("title", "t", "subtitle", "s", "legend", true,
                "fontFamily", "Serif", "titleFontSize", 30, "labelFontSize", 15, "tickLabelFontSize", 7, "legendFontSize", 9,
                "textColor", "blue", "valueAxisColor", "red"));
        final CategoryPlot plot = chart.getCategoryPlot();
        assertEquals("Serif", chart.getTitle().getFont().getFamily());
        assertEquals(30, chart.getTitle().getFont().getSize());
        assertEquals(Color.BLUE, chart.getTitle().getPaint());
        assertEquals("s", ((TextTitle) chart.getSubtitle(0)).getText());
        assertEquals(9, chart.getLegend().getItemFont().getSize());
        assertEquals(Color.BLUE, chart.getLegend().getItemPaint());
        assertEquals("Serif", plot.getDomainAxis().getLabelFont().getFamily());
        assertEquals(15, plot.getDomainAxis().getLabelFont().getSize());
        assertEquals(7, plot.getRangeAxis().getTickLabelFont().getSize());
        assertEquals(Color.BLUE, plot.getDomainAxis().getLabelPaint());
        assertEquals(Color.RED, plot.getRangeAxis().getLabelPaint());
    }

    @Test
    void chartOptions() throws Exception {
        final JFreeChart chart = createExample("XYLineChart", "xylinedata.xml", Map.of("legend", true, "legendPosition", "Right",
                "padding", 12, "borderVisible", true, "borderColor", "red", "gridlineColor", "green"));
        assertEquals(RectangleEdge.RIGHT, chart.getLegend().getPosition());
        assertEquals(12, chart.getPadding().getLeft());
        assertTrue(chart.isBorderVisible());
        assertEquals(Color.RED, chart.getBorderPaint());
        assertEquals(new Color(0, 128, 0), chart.getXYPlot().getRangeGridlinePaint());
    }

    @Test
    void axes() throws Exception {
        final XYPlot plot = createExample("XYLineChart", "xylinedata.xml", Map.of("domainAxisColor", "red", "rangeAxisColor", "blue",
                "domainAxisVisible", false, "rangeInverted", true, "rangeTickUnit", 2.5, "rangeNumberFormat", "0.00",
                "domainNumberFormat", "0%", "domainVerticalTickLabels", true)).getXYPlot();
        final NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        assertEquals(Color.RED, plot.getDomainAxis().getLabelPaint());
        assertEquals(Color.BLUE, rangeAxis.getLabelPaint());
        assertFalse(plot.getDomainAxis().isVisible());
        assertTrue(plot.getDomainAxis().isVerticalTickLabels());
        assertFalse(plot.getDomainAxis().isInverted());
        assertTrue(rangeAxis.isVisible());
        assertTrue(rangeAxis.isInverted());
        assertEquals(2.5, rangeAxis.getTickUnit().getSize());
        assertEquals("2.50", rangeAxis.getTickUnit().valueToString(2.5));
        assertEquals("50%", ((NumberAxis) plot.getDomainAxis()).getNumberFormatOverride().format(0.5));
    }

    @Test
    void logarithmicAxes() throws Exception {
        final String data = "<XYDataset><Series name='s'><Item><X>1</X><Y>0.5</Y></Item><Item><X>1000</X><Y>20000</Y></Item></Series></XYDataset>";
        final JFreeChart chart = createChart("XYLineChart", data, Map.of("domainLogarithmic", true, "rangeLogarithmic", true, "rangeLowerBound", 0.1));
        assertInstanceOf(LogarithmicAxis.class, chart.getXYPlot().getDomainAxis());
        assertInstanceOf(LogarithmicAxis.class, chart.getXYPlot().getRangeAxis());
        assertEquals(0.1, chart.getXYPlot().getRangeAxis().getLowerBound(), 1e-9);
        render(chart);

        final JFreeChart bars = createExample("BarChart", "salesdata.xml", Map.of("rangeLogarithmic", true, "valueAxisLabel", "v"));
        assertInstanceOf(LogarithmicAxis.class, bars.getCategoryPlot().getRangeAxis());
        assertEquals("v", bars.getCategoryPlot().getRangeAxis().getLabel());
        render(bars);
        // no error for zero and negative values
        render(createChart("XYLineChart", data.replace("0.5", "-5"), Map.of("rangeLogarithmic", true)));
        render(createChart("XYLineChart", data.replace("0.5", "0"), Map.of("rangeLogarithmic", true)));

        assertThrows(IllegalArgumentException.class, () -> createExample("TimeSeriesChart", "timeseriesdata.xml", Map.of("domainLogarithmic", true)));
    }

    @Test
    void timeBounds() throws Exception {
        final DateAxis axis = (DateAxis) createExample("TimeSeriesBarChart", "dailydata.xml",
                Map.of("timeLowerBound", "2026-12-03", "timeUpperBound", "2026-12-05T12:00:00Z", "timeZone", "Europe/Amsterdam")).getXYPlot().getDomainAxis();
        assertEquals(Instant.parse("2026-12-02T23:00:00Z").toEpochMilli(), axis.getRange().getLowerBound());
        assertEquals(Instant.parse("2026-12-05T12:00:00Z").toEpochMilli(), axis.getRange().getUpperBound());
        assertThrows(IllegalArgumentException.class, () -> createExample("TimeSeriesBarChart", "dailydata.xml", Map.of("timeLowerBound", "soon")));
    }

    @Test
    void marginsOfCategories() throws Exception {
        final CategoryPlot plot = createExample("BarChart", "salesdata.xml", Map.of("rangeUpperMargin", 0.5, "domainLowerMargin", 0.2,
                "categoryMargin", 0.4, "barMargin", 0.3, "maximumBarWidth", 0.1, "barOutlinesVisible", true)).getCategoryPlot();
        final BarRenderer renderer = (BarRenderer) plot.getRenderer();
        assertEquals(64 * 1.5, plot.getRangeAxis().getUpperBound(), 1e-9);
        assertEquals(0.2, plot.getDomainAxis().getLowerMargin());
        assertEquals(0.4, plot.getDomainAxis().getCategoryMargin());
        assertEquals(0.3, renderer.getItemMargin());
        assertEquals(0.1, renderer.getMaximumBarWidth());
        assertTrue(renderer.isDrawBarOutline());
    }

    @Test
    void widthOfBars() throws Exception {
        final String data = "<XYDataset><Series name='s'><Item><X>10</X><Y>1</Y></Item><Item><X>20</X><Y>2</Y></Item></Series></XYDataset>";
        for (final String chartType : List.of("XYBarChart", "ClusteredXYBarChart", "StackedXYBarChart")) {
            final IntervalXYDataset dataset = (IntervalXYDataset) createChart(chartType, data, Map.of("barWidth", 0.5)).getXYPlot().getDataset();
            assertEquals(5, dataset.getEndXValue(0, 0) - dataset.getStartXValue(0, 0), 1e-9, chartType);
        }
        final IntervalXYDataset dataset = (IntervalXYDataset) createChart("XYBarChart", data, Map.of()).getXYPlot().getDataset();
        assertEquals(1, dataset.getEndXValue(0, 0) - dataset.getStartXValue(0, 0), 1e-9);
    }

    @Test
    void lines() throws Exception {
        final Map<String, ?> options = Map.of("lineWidth", 2, "lineStyles", List.of("solid", "Dashed"), "linesVisible", false, "shapesVisible", true);
        final LineAndShapeRenderer category = (LineAndShapeRenderer) createExample("LineChart", "salesdata.xml", options).getCategoryPlot().getRenderer();
        assertFalse(category.getDefaultLinesVisible());
        assertTrue(category.getDefaultShapesVisible());
        assertNull(((BasicStroke) category.getSeriesStroke(0)).getDashArray());
        assertEquals(12, ((BasicStroke) category.getSeriesStroke(1)).getDashArray()[0]);
        assertEquals(2, ((BasicStroke) category.getSeriesStroke(2)).getLineWidth());

        final XYLineAndShapeRenderer xy = (XYLineAndShapeRenderer) createExample("XYLineChart", "xylinedata.xml", options).getXYPlot().getRenderer();
        assertFalse(xy.getDefaultLinesVisible());
        assertTrue(xy.getDefaultShapesVisible());
        assertEquals(2, ((BasicStroke) xy.getSeriesStroke(0)).getLineWidth());
    }

    @Test
    void itemLabels() throws Exception {
        final Map<String, ?> options = Map.of("itemLabelsVisible", true, "itemLabelFormat", "{0}={2}", "itemLabelNumberFormat", "0.0");
        final CategoryPlot category = createExample("BarChart", "salesdata.xml", options).getCategoryPlot();
        assertTrue(category.getRenderer().getDefaultItemLabelsVisible());
        assertEquals("North=42.0", category.getRenderer().getDefaultItemLabelGenerator().generateLabel(category.getDataset(), 0, 0));

        final XYPlot xy = createChart("XYLineChart", "<XYDataset><Series name='s'><Item><X>1</X><Y>2</Y></Item></Series></XYDataset>", options).getXYPlot();
        assertEquals("s=2.0", xy.getRenderer().getDefaultItemLabelGenerator().generateLabel(xy.getDataset(), 0, 0));
    }

    @Test
    void percentages() throws Exception {
        final CategoryPlot plot = createExample("StackedBarChart", "salesdata.xml", Map.of("stackedAsPercentages", true)).getCategoryPlot();
        assertEquals(1, plot.getRangeAxis().getUpperBound(), 1e-9);
        assertEquals("50%", ((NumberAxis) plot.getRangeAxis()).getNumberFormatOverride().format(0.5));
        render(createExample("StackedAreaChart", "salesdata.xml", Map.of("stackedAsPercentages", true)));
        render(createExample("StackedXYBarChart", "clusteredxydata.xml", Map.of("stackedAsPercentages", true)));
        assertThrows(IllegalArgumentException.class, () -> createExample("BarChart", "salesdata.xml", Map.of("stackedAsPercentages", true)));
    }

    @Test
    void markers() throws Exception {
        final CategoryPlot category = createExample("BarChart", "salesdata.xml", Map.of("rangeMarkers", List.of(
                Map.of("value", 200, "label", "Target", "color", "blue"), Map.of("from", 1, "to", 5)))).getCategoryPlot();
        final ValueMarker line = (ValueMarker) category.getRangeMarkers(Layer.FOREGROUND).iterator().next();
        final IntervalMarker area = (IntervalMarker) category.getRangeMarkers(Layer.BACKGROUND).iterator().next();
        assertEquals(200, line.getValue());
        assertEquals("Target", line.getLabel());
        assertEquals(Color.BLUE, line.getPaint());
        assertEquals(5, area.getEndValue());
        // the target is above all values
        assertTrue(category.getRangeAxis().getRange().contains(200));
        // but a configured range does not change
        assertEquals(100, createExample("BarChart", "salesdata.xml", Map.of("rangeMarkers", 200, "rangeUpperBound", 100))
                .getCategoryPlot().getRangeAxis().getUpperBound());

        final XYPlot time = createExample("TimeSeriesBarChart", "dailydata.xml", Map.of("domainMarkers", "2026-12-05", "rangeMarkers", List.of(10, 20))).getXYPlot();
        assertEquals(2, time.getRangeMarkers(Layer.FOREGROUND).size());
        assertEquals(Instant.parse("2026-12-05T00:00:00Z").toEpochMilli(), ((ValueMarker) time.getDomainMarkers(Layer.FOREGROUND).iterator().next()).getValue());
    }

    @Test
    void pies() throws Exception {
        final String data = "<PieDataset><Item><Key>a</Key><Value>1</Value></Item><Item><Key>b</Key><Value>2</Value></Item></PieDataset>";
        final PiePlot<?> pie = (PiePlot<?>) createChart("PieChart", data, Map.of("pieStartAngle", 45, "pieLabelsVisible", false,
                "pieExplodedSections", Map.of("a", 0.3))).getPlot();
        assertEquals(45, pie.getStartAngle());
        assertNull(pie.getLabelGenerator());
        assertEquals(0.3, pie.getMaximumExplodePercent());
        assertEquals(0.5, ((RingPlot) createChart("RingChart", data, Map.of("ringSectionDepth", 0.5)).getPlot()).getSectionDepth());
    }

    @Test
    void combinedCharts() throws Exception {
        final String data = """
                <CombinedDataset>
                    <XYDataset><Series name='a'><Item><X>1</X><Y>1</Y></Item><Item><X>2</X><Y>5</Y></Item></Series></XYDataset>
                    <XYDataset><Series name='b'><Item><X>1</X><Y>100</Y></Item><Item><X>2</X><Y>500</Y></Item></Series></XYDataset>
                </CombinedDataset>""";
        final Map<String, Object> options = new HashMap<>(Map.of("fontFamily", "Serif", "legend", true, "legendPosition", "top", "charts", List.of(
                Map.of("type", "XYLineChart", "rangeNumberFormat", "0.0"),
                Map.of("type", "XYLineChart", "rangeMarkers", 900, "domainMarkers", 7, "rangeAxisColor", "red"))));

        final JFreeChart overlay = createChart("OverlayChart", data, options);
        final XYPlot plot = overlay.getXYPlot();
        assertEquals(RectangleEdge.TOP, ((LegendTitle) overlay.getLegend()).getPosition());
        assertEquals("Serif", plot.getRangeAxis(1).getTickLabelFont().getFamily());
        assertNull(plot.getRangeMarkers(0, Layer.FOREGROUND));
        assertEquals(1, plot.getRangeMarkers(1, Layer.FOREGROUND).size());
        assertTrue(plot.getRangeAxis(1).getRange().contains(900));
        assertTrue(plot.getRangeAxis(0).getUpperBound() < 10);

        options.put("textColor", "blue");
        final JFreeChart combined = createChart("CombinedDomainChart", data, options);
        final List<XYPlot> plots = ((CombinedDomainXYPlot) combined.getPlot()).getSubplots();
        assertEquals("Serif", plots.get(0).getRangeAxis().getTickLabelFont().getFamily());
        assertEquals(Color.BLUE, plots.get(0).getRangeAxis().getLabelPaint());
        assertEquals(Color.RED, plots.get(1).getRangeAxis().getLabelPaint());
        assertTrue(plots.get(1).getRangeAxis().getRange().contains(900));
        assertTrue(((CombinedDomainXYPlot) combined.getPlot()).getDomainAxis().getRange().contains(7));
        render(combined);
    }

    @Test
    void invalidValues() {
        for (final Map<String, ?> options : List.of(
                Map.of("titleFontSize", 0), Map.of("legendPosition", "middle"), Map.of("rangeTickUnit", 0), Map.of("rangeTickUnit", -1),
                Map.of("rangeNumberFormat", "0.0.0"), Map.of("barMargin", 2), Map.of("barWidth", 0), Map.of("padding", -1),
                Map.of("lineStyles", "wavy"), Map.of("pieExplodedSections", "a"), Map.of("rangeMarkers", Map.of("label", "x")),
                Map.of("rangeMarkers", Map.of("from", 1)), Map.of("rangeMarkers", Map.of("value", 1, "to", 2)),
                Map.of("rangeMarkers", Map.of("value", 1, "width", 2)))) {
            assertThrows(XPathException.class, () -> new Configuration().parse(options), options.toString());
        }
        for (final Map<String, ?> options : List.of(Map.of("rangeMarkers", "high"), Map.of("domainMarkers", 1),
                Map.of("rangeMarkers", Map.of("from", 5, "to", 1)))) {
            assertThrows(IllegalArgumentException.class, () -> createExample("BarChart", "salesdata.xml", options), options.toString());
        }
    }

    /**
     * An option that a chart does not have is ignored, all chart types must accept these.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("org.exist.xquery.modules.jfreechart.chart.ChartRenderingTest#chartTypes")
    void allChartTypes(final String chartType, final String dataFile) throws Exception {
        final Map<String, Object> options = new HashMap<>(Map.of("title", "t", "subtitle", "s", "legend", true, "legendPosition", "left",
                "fontFamily", "Serif", "tickLabelFontSize", 8, "textColor", "navy", "gridlineColor", "gray", "padding", 5, "borderVisible", true));
        options.putAll(Map.of("domainInverted", true, "rangeInverted", true, "rangeNumberFormat", "0.0", "domainVerticalTickLabels", true,
                "lineWidth", 2, "lineStyles", "dotted", "linesVisible", true, "shapesVisible", true, "itemLabelsVisible", true, "barMargin", 0.1));
        options.putAll(Map.of("categoryMargin", 0.1, "maximumBarWidth", 0.1, "barOutlinesVisible", true, "barWidth", 0.5,
                "pieStartAngle", 10, "pieLabelsVisible", true, "ringSectionDepth", 0.4, "pieExplodedSections", Map.of("Java", 0.2)));
        render(createExample(chartType, dataFile, options));
    }

    private static JFreeChart createExample(final String chartType, final String file, final Map<String, ?> options) throws Exception {
        final Configuration config = new Configuration();
        config.parse(options);
        return JFreeChartFactory.createJFreeChart(chartType, config, NodeReader.open(null, InMemoryNodes.example(file)));
    }

    private static JFreeChart createChart(final String chartType, final String data, final Map<String, ?> options) throws Exception {
        final Configuration config = new Configuration();
        config.parse(options);
        return JFreeChartFactory.createJFreeChart(chartType, config, NodeReader.open(null, InMemoryNodes.parse(data)));
    }

    private static void render(final JFreeChart chart) throws Exception {
        assertTrue(RendererFactory.getRenderer("png").render(chart, new Configuration()).size() > 0);
    }
}
