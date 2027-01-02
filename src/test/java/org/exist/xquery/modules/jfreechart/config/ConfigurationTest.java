/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.config;

import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.InMemoryNodes;
import org.exist.xquery.modules.jfreechart.JFreeCharting;
import org.exist.xquery.modules.jfreechart.chart.JFreeChartFactory;
import org.exist.xquery.modules.jfreechart.exist.NodeReader;
import org.exist.xquery.modules.jfreechart.render.PNGrenderer;
import org.exist.xquery.modules.jfreechart.render.RendererFactory;
import org.exist.xquery.modules.jfreechart.render.SVGZrenderer;
import org.exist.xquery.value.FunctionParameterSequenceType;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.SpiderWebPlot;
import org.jfree.chart.plot.XYPlot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.FieldSource;

import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests how the chart type and the configuration are applied to the chart.
 */
class ConfigurationTest {

    @Test
    void unknownChartType() {
        final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> createChart("PieChrt", "piedata.xml", Map.of()));
        assertTrue(ex.getMessage().startsWith("Unknown chart type 'PieChrt'. Supported chart types: "), ex.getMessage());
    }

    @Test
    void imageTypes() {
        assertInstanceOf(SVGZrenderer.class, RendererFactory.getRenderer(null));
        assertInstanceOf(SVGZrenderer.class, RendererFactory.getRenderer(new Configuration().getImageType()));
        assertInstanceOf(PNGrenderer.class, RendererFactory.getRenderer("png"));
        assertInstanceOf(SVGZrenderer.class, RendererFactory.getRenderer("SvgZ"));
        final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> RendererFactory.getRenderer("gif"));
        assertEquals("Unknown image type 'gif'. Supported image types: png jpg svg svgz.", ex.getMessage());
    }

    @Test
    void titleColor() throws Exception {
        assertNull(createChart("BarChart", "categorydata.xml", Map.of("titleColor", "red")).getTitle());
        assertEquals(Color.RED, createChart("BarChart", "categorydata.xml",
                Map.of("title", "t", "titleColor", "red")).getTitle().getPaint());
    }

    @Test
    void spiderWebChartBounds() throws Exception {
        final JFreeChart chart = createChart("SpiderWebChart", "categorydata.xml",
                Map.of("rangeLowerBound", 1, "rangeUpperBound", 90));
        assertEquals(90, ((SpiderWebPlot) chart.getPlot()).getMaxValue());
        createChart("SpiderWebChart", "categorydata.xml", Map.of("rangeLowerBound", 1));
    }

    @Test
    void barChartWithNumbers() throws Exception {
        final XYPlot plot = createChart("XYBarChart", "xydata.xml", Map.of()).getXYPlot();
        assertInstanceOf(NumberAxis.class, plot.getDomainAxis());
    }

    @ParameterizedTest
    @CsvSource({"XYLineChart, xydata.xml", "BarChart, categorydata.xml"})
    void gridlinesAreVisibleOnTheBackground(final String chartType, final String dataFile) throws Exception {
        assertEquals(Color.LIGHT_GRAY, gridlineColor(createChart(chartType, dataFile, Map.of())));
        assertEquals(Color.WHITE, gridlineColor(createChart(chartType, dataFile, Map.of("plotBackgroundColor", "gray"))));
    }

    @Test
    void documentedParametersExist() {
        final String description = ((FunctionParameterSequenceType) JFreeCharting.FUNCTION_SIGNATURES[0].getArgumentTypes()[1]).getDescription();
        final Set<String> names = new TreeSet<>();
        final Matcher matcher = Pattern.compile("[a-z][A-Za-z]+").matcher(
                description.substring(description.indexOf("Supported parameters:") + 21).replaceAll("\\(.*?\\)", ""));
        while (matcher.find()) {
            names.add(matcher.group());
        }
        assertTrue(names.contains("tableOrder"));

        for (final String name : names) {
            try {
                createChart("BarChart", "categorydata.xml", Map.of(name, 1));
            } catch (final Exception ex) {
                // the value may be wrong, but the name must be known
                assertFalse(ex.getMessage().contains("Unexpected key"), name);
            }
        }
    }

    @Test
    void typesOfValues() throws Exception {
        final Configuration config = new Configuration();
        config.parse(Map.of("width", 700, "height", "2.0E2", "legend", true, "tooltips", "yes", "foregroundAlpha", 0.5,
                "title", List.of("t"), "seriesColors", "red, blue", "rangeAxisLabel", List.of(), "domainAxisLabel", ""));
        assertEquals(700, config.getImageWidth());
        assertEquals(200, config.getImageHeight());
        assertTrue(config.isGenerateLegend());
        assertTrue(config.isGenerateTooltips());
        assertEquals(0.5f, config.getForegroundAlpha());
        assertEquals("t", config.getTitle());
        assertEquals(List.of("red", "blue"), config.getSeriesColors());
        // the same as options that are not present
        assertNull(config.getRangeAxisLabel());
        assertNull(config.getDomainAxisLabel());
    }

    private static final List<Map<String, ?>> INVALID_OPTIONS = List.of(
                Map.of("widht", 700), Map.of("width", "wide"), Map.of("width", 1.5), Map.of("legend", "maybe"),
                Map.of("width", List.of(1, 2)), Map.of("title", Map.of("a", "b")), Map.of("type", "BarChart"),
                Map.of("titleColor", "nocolor"), Map.of("charts", "BarChart"));

    @ParameterizedTest
    @FieldSource("INVALID_OPTIONS")
    void invalidOptions(final Map<String, ?> options) {
        assertThrows(XPathException.class, () -> new Configuration().parse(options));
    }

    private static final List<Map<String, ?>> SECTION_COLORS = List.of(
            Map.of("sectionColors", Map.of("a", "red", "b", "blue")),
            Map.of("sectionColors", "a, red, b, blue"),
            Map.of("sectionColors", List.of("a", "red", "b", "blue")),
            Map.of("sectionColors", "a; red; b; blue", "sectionColorsDelimiter", ";"));

    @ParameterizedTest
    @FieldSource("SECTION_COLORS")
    void sectionColors(final Map<String, ?> options) throws Exception {
        final PiePlot<?> plot = (PiePlot<?>) createChart("PieChart", "piedata.xml", options).getPlot();
        assertEquals(Color.RED, plot.getSectionPaint("a"));
        assertEquals(Color.BLUE, plot.getSectionPaint("b"));
    }

    @Test
    void sectionColorsOfMultiplePies() throws Exception {
        for (final Object colors : List.of("red,blue", List.of("red", "blue"))) {
            assertEquals(Color.RED, createChart("MultiplePieChart", "salesdata.xml", Map.of("sectionColors", colors))
                    .getPlot().getDrawingSupplier().getNextPaint());
        }
        assertThrows(IllegalArgumentException.class, () -> createChart("MultiplePieChart", "salesdata.xml",
                Map.of("sectionColors", Map.of("North", "red"))));
    }

    @Test
    void allOptionsAreDocumented() throws Exception {
        final String description = ((FunctionParameterSequenceType) JFreeCharting.FUNCTION_SIGNATURES[0].getArgumentTypes()[1]).getDescription();
        final String readme = Files.readString(Path.of("README.md"));
        final String code = Files.readString(Path.of("src/main/java/org/exist/xquery/modules/jfreechart/config/Configuration.java"));
        final Matcher matcher = Pattern.compile("case \"([a-zA-Z]+)\":").matcher(code);
        int count = 0;
        while (matcher.find()) {
            final String name = matcher.group(1);
            // keys of the maps of a combined chart and a marker, and the values of legendPosition
            if (!Set.of("type", "weight", "sharedRangeAxis", "value", "from", "to", "label", "color",
                    "top", "bottom", "left", "right").contains(name)) {
                assertTrue(Pattern.compile("\\b" + name + "\\b").matcher(description).find(), name);
                assertTrue(readme.contains("`" + name + "`"), name);
                count++;
            }
        }
        assertTrue(count > 100);
    }

    private static Object gridlineColor(final JFreeChart chart) {
        return chart.getPlot() instanceof final XYPlot plot ? plot.getRangeGridlinePaint() : chart.getCategoryPlot().getRangeGridlinePaint();
    }

    private static JFreeChart createChart(final String chartType, final String data, final Map<String, ?> options) throws Exception {
        final Configuration config = new Configuration();
        config.parse(options);
        return JFreeChartFactory.createJFreeChart(chartType, config, NodeReader.open(null, InMemoryNodes.example(data)));
    }
}
