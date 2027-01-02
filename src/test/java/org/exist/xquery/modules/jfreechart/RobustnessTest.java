/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.chart.ChartRenderingTest;
import org.exist.xquery.modules.jfreechart.chart.JFreeChartFactory;
import org.exist.xquery.modules.jfreechart.config.Colour;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.exist.NodeReader;
import org.exist.xquery.modules.jfreechart.render.RendererFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.LogarithmicAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.junit.Test;

import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Unusual data and options must give a chart or a clear error, and must not take all memory or time.
 */
public class RobustnessTest {

    private static final String XY = "<XYDataset><Series name='s'><Item><X>%s</X><Y>1</Y></Item><Item><X>%s</X><Y>2</Y></Item></Series></XYDataset>";
    private static final String WIND = "<WindDataset><Series name='s'><Item><X>2026-01-01</X><Direction>9</Direction><Force>%s</Force></Item></Series></WindDataset>";

    @Test(timeout = 60_000)
    public void unusualDataForAllChartTypes() throws Exception {
        for (final Object[] type : ChartRenderingTest.chartTypes()) {
            final String chartType = (String) type[0];
            final String data = Files.readString(InMemoryNodes.EXAMPLES.resolve((String) type[1])).replaceAll("(?s)<!--.*?-->", "");
            final Matcher root = Pattern.compile("<(\\w+Dataset)").matcher(data);
            assertTrue(root.find());
            final String numbers = "<(Value|Y|Z|High|Close|Force|DeltaY)>[^<]*</\\1>";
            for (final String unusual : List.of("<" + root.group(1) + "/>", data.replaceAll("(?s)<Item>.*?</Item>", ""),
                    data.replaceFirst(numbers, "<$1>INF</$1>"), data.replaceFirst(numbers, "<$1/>"), data.replaceAll(numbers, "<$1>0</$1>"))) {
                try {
                    render(create(chartType, Map.of("legend", true), unusual));
                } catch (final IllegalArgumentException ex) {
                    // the function reports the message to the user
                    assertNotNull(chartType, ex.getMessage());
                }
            }
        }
    }

    @Test
    public void invalidOptions() {
        for (final Map<String, ?> options : List.of(
                Map.of("width", 0), Map.of("height", -1), Map.of("width", 10_001), Map.of("imageType", "png", "width", 9000, "height", 9000),
                Map.of("dotWidth", 0), Map.of("dotHeight", 1001), Map.of("histogramBins", 10_001), Map.of("lineWidth", -1), Map.of("lineWidth", "NaN"),
                Map.of("foregroundAlpha", 1.1), Map.of("foregroundAlpha", -1), Map.of("rangeUpperBound", "Infinity"), Map.of("domainLowerMargin", "NaN"),
                Map.of("pieSectionLabel", "{"), Map.of("itemLabelFormat", "{x}"), Map.of("categoryItemLabelGeneratorParameter", "{"),
                Map.of("pieSectionNumberFormat", "0.0.0"), Map.of("pieSectionPercentFormat", "0.0.0"), Map.of("categoryItemLabelGeneratorNumberFormat", "0.0.0"))) {
            assertThrows(options.toString(), XPathException.class, () -> new Configuration().parse(options));
        }
    }

    @Test
    public void largeSvgIsAllowed() throws Exception {
        new Configuration().parse(Map.of("width", 9000, "height", 9000));
    }

    @Test
    public void colors() throws Exception {
        for (final String invalid : List.of("-1", "1FFFFFF", "nonsense")) {
            assertThrows(invalid, XPathException.class, () -> Colour.getColor(invalid));
        }
        for (final Object[] type : ChartRenderingTest.chartTypes()) {
            for (final List<String> colors : List.of(List.of("null"), List.of("red", "null"), List.of("null", "red"))) {
                render(create((String) type[0], Map.of("seriesColors", colors, "sectionColors", colors, "legend", true),
                        Files.readString(InMemoryNodes.EXAMPLES.resolve((String) type[1]))));
            }
        }
    }

    @Test(timeout = 30_000)
    public void timeAxisIsLimited() {
        assertInvalid("The time axis is longer than 10000 years, please check the dates.", "TimeSeriesChart", Map.of(), XY.formatted("2026-01-01", "9999999-01-01"));
        assertInvalid("The time axis is longer than 10000 years, please check the dates.", "TimeSeriesChart", Map.of("timeUpperBound", "9999999-01-01"),
                XY.formatted("2026-01-01", "2026-01-02"));
    }

    @Test(timeout = 30_000)
    public void dataFarOutsideTheAxis() throws Exception {
        final String message = "The data is too far outside the lower and upper bound of an axis.";
        final Map<String, ?> bounds = Map.of("domainLowerBound", 0, "domainUpperBound", 10, "lineStyles", "dashed");
        assertInvalid(message, "XYLineChart", bounds, XY.formatted("1", "1E9"));
        assertInvalid(message, "XYLineChart", bounds, XY.formatted("-1E9", "1"));
        assertInvalid(message, "XYLineChart", Map.of("domainLowerBound", 0, "domainUpperBound", 1, "width", 10_000, "height", 100), XY.formatted("1", "2000"));
        // zooming in is possible
        render(create("XYLineChart", bounds, XY.formatted("-1000", "1000")));

        assertInvalid("The <Force> must be 0 to 1000.", "WindPlot", Map.of(), WIND.formatted("1E18"));
        render(create("WindPlot", Map.of(), WIND.formatted("1000")));
    }

    @Test(timeout = 30_000)
    public void deepData() throws Exception {
        // eXist-db supports 32767 levels in memory
        final int depth = 30_000;
        final StringBuilder data = new StringBuilder("<PieDataset><Unknown>");
        data.repeat("<a>", depth);
        data.repeat("</a>", depth);
        data.append("</Unknown></PieDataset>");
        try {
            create("PieChart", Map.of(), data.toString());
        } catch (final IllegalArgumentException ex) {
            assertNotNull(ex.getMessage());
        }
    }

    @Test
    public void labelGeneratorDoesNotRunOtherClasses() {
        final XPathException ex = assertThrows(XPathException.class,
                () -> create("BarChart", Map.of("categoryItemLabelGeneratorClass", OtherClass.class.getName()), Files.readString(InMemoryNodes.EXAMPLES.resolve("salesdata.xml"))));
        assertTrue(ex.getMessage(), ex.getMessage().contains("Wrong value for \"categoryItemLabelGeneratorClass\""));
        assertFalse(System.getProperties().containsKey(OtherClass.PROPERTY));
    }

    @Test
    public void chartTypesForTests() throws Exception {
        assertEquals(5, JFreeChartFactory.TEST_CHART_TYPES.size());
        for (final String type : JFreeChartFactory.TEST_CHART_TYPES) {
            final String message = "The chart type '" + type + "' is not available, use '" + type.replace("3D", "") + "'.";
            final Configuration part = new Configuration();
            part.parse(Map.of("charts", List.of(Map.of("type", "BarChart"), Map.of("type", type))));
            assertEquals(message, assertThrows(IllegalArgumentException.class,
                    () -> JFreeChartFactory.verifyAvailable(type, new Configuration())).getMessage());
            assertEquals(message, assertThrows(IllegalArgumentException.class,
                    () -> JFreeChartFactory.verifyAvailable("OverlayChart", part)).getMessage());
            assertFalse(JFreeChartFactory.CHART_TYPES.contains(type));
        }
        JFreeChartFactory.verifyAvailable("BarChart", new Configuration());
    }

    @Test
    public void labelGeneratorNames() throws Exception {
        for (final String name : List.of("StandardCategoryItemLabelGenerator", "IntervalCategoryItemLabelGenerator")) {
            for (final String prefix : List.of("", "org.jfree.chart.labels.")) {
                final Configuration config = new Configuration();
                config.parse(Map.of("categoryItemLabelGeneratorClass", prefix + name));
                assertEquals(name, config.getCategoryItemLabelGeneratorClass());
            }
            for (final String prefix : List.of("org.example.", "org.jfree.chart.labels.org.jfree.chart.labels.", ".")) {
                assertThrows(XPathException.class, () -> new Configuration().parse(Map.of("categoryItemLabelGeneratorClass", prefix + name)));
            }
        }
    }

    /** A valid generator that is not in the list: the static initializer must not run. */
    public static class OtherClass extends StandardCategoryItemLabelGenerator {
        // a constant, reading it does not initialize the class
        static final String PROPERTY = "jfreechart.test.initialized";

        static {
            System.setProperty(PROPERTY, "true");
        }
    }

    @Test
    public void logarithmicNumberAxis() throws Exception {
        final JFreeChart chart = create("XYLineChart", Map.of("useDomainNumberAxis", true, "domainLogarithmic", true), XY.formatted("1", "1000"));
        assertEquals(LogarithmicAxis.class, chart.getXYPlot().getDomainAxis().getClass());
    }

    private static void assertInvalid(final String message, final String chartType, final Map<String, ?> options, final String data) {
        assertEquals(message, assertThrows(message, IllegalArgumentException.class, () -> create(chartType, options, data)).getMessage());
    }

    private static JFreeChart create(final String chartType, final Map<String, ?> options, final String data) throws Exception {
        final Configuration config = new Configuration();
        config.parse(options);
        return JFreeChartFactory.createJFreeChart(chartType, config, NodeReader.open(null, InMemoryNodes.parse(data)));
    }

    private static void render(final JFreeChart chart) throws Exception {
        assertTrue(RendererFactory.getRenderer("png").render(chart, new Configuration()).size() > 0);
    }
}
