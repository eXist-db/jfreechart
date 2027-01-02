/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.chart;

import org.exist.dom.memtree.DocumentImpl;
import org.exist.xquery.XQueryContext;
import org.exist.xquery.modules.jfreechart.InMemoryNodes;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.exist.NodeReader;
import org.exist.xquery.modules.jfreechart.exist.NodeWriter;
import org.exist.xquery.modules.jfreechart.render.RendererFactory;
import org.exist.xquery.modules.jfreechart.render.SVGrenderer;
import org.jfree.chart.JFreeChart;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Node;

import javax.imageio.ImageIO;
import javax.xml.stream.XMLStreamReader;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Renders the example datasets as each chart type, in each image format.
 */
@ParameterizedClass(name = "{0}")
@MethodSource("chartTypes")
public class ChartRenderingTest {

    public static Object[][] chartTypes() {
        return new Object[][]{
                {"AreaChart", "categorydata.xml"},
                {"BarChart", "categorydata.xml"},
                {"BarChart3D", "categorydata.xml"},
                {"LineChart", "categorydata.xml"},
                {"LineChart3D", "categorydata.xml"},
                {"MultiplePieChart", "categorydata.xml"},
                {"MultiplePieChart3D", "categorydata.xml"},
                {"SpiderWebChart", "categorydata.xml"},
                {"StackedAreaChart", "categorydata.xml"},
                {"StackedBarChart", "categorydata.xml"},
                {"StackedBarChart3D", "categorydata.xml"},
                {"WaterfallChart", "categorydata.xml"},
                {"PieChart", "piedata.xml"},
                {"PieChart3D", "piedata.xml"},
                {"RingChart", "piedata.xml"},
                {"ScatterPlot", "xydata.xml"},
                {"XYAreaChart", "xydata.xml"},
                {"XYBarChart", "xydata.xml"},
                {"XYLineChart", "xydata.xml"},
                {"TimeSeriesChart", "timeseriesdata.xml"},
                {"BubbleChart", "xyzdata.xml"},
                {"WaferMapChart", "waferdata.xml"},
                {"LayeredBarChart", "salesdata.xml"},
                {"GroupedStackedBarChart", "groupeddata.xml"},
                {"LevelChart", "salesdata.xml"},
                {"MinMaxChart", "salesdata.xml"},
                {"CategoryStepChart", "salesdata.xml"},
                {"CategoryScatterPlot", "boxandwhiskerdata.xml"},
                {"ClusteredXYBarChart", "clusteredxydata.xml"},
                {"StackedXYBarChart", "clusteredxydata.xml"},
                {"TimeSeriesBarChart", "dailydata.xml"},
                {"XYBezierChart", "splinedata.xml"},
                {"SamplingXYLineChart", "cyclicdata.xml"},
                {"FastScatterPlot", "scatterdata.xml"},
                {"ColorScatterPlot", "colorscatterdata.xml"},
                {"VectorPlot", "vectordata.xml"},
                {"DeviationStepChart", "deviationdata.xml"},
                {"XYBoxAndWhiskerChart", "boxandwhiskerxydata.xml"},
                {"PieComparisonChart", "piecomparisondata.xml"},
                {"HeatMapChart", "heatmapdata.xml"},
                {"StatisticalBarChart", "statisticaldata.xml"},
                {"StatisticalLineChart", "statisticaldata.xml"},
                {"XYErrorChart", "yintervaldata.xml"},
                {"IntervalBarChart", "intervaldata.xml"},
                {"XYIntervalBarChart", "yintervaldata.xml"},
                {"PolarChart", "polardata.xml"},
                {"StackedXYAreaChart", "stackedxydata.xml"},
                {"XYStepChart", "stepdata.xml"},
                {"XYStepAreaChart", "stepdata.xml"},
                {"XYSplineChart", "splinedata.xml"},
                {"XYDifferenceChart", "differencedata.xml"},
                {"DeviationChart", "deviationdata.xml"},
                {"CandlestickChart", "ohlcdata.xml"},
                {"HighLowChart", "ohlcdata.xml"},
                {"WindPlot", "winddata.xml"},
                {"GanttChart", "taskdata.xml"},
                {"Histogram", "histogramdata.xml"},
                {"BoxAndWhiskerChart", "boxandwhiskerdata.xml"},
                {"DialChart", "valuedata.xml"},
                {"MeterChart", "valuedata.xml"},
                {"ThermometerChart", "valuedata.xml"},
                {"CompassChart", "valuedata.xml"},
                {"FlowChart", "flowdata.xml"},
        };
    }

    private final String chartType;
    private final String dataFile;

    ChartRenderingTest(final String chartType, final String dataFile) {
        this.chartType = chartType;
        this.dataFile = dataFile;
    }

    @Test
    void png() throws Exception {
        assertImage(render("png"));
    }

    @Test
    void jpg() throws Exception {
        assertImage(render("jpg"));
    }

    @Test
    void svg() throws Exception {
        assertSvg(render("svg"));
    }

    @Test
    void svgz() throws Exception {
        try (final InputStream is = new GZIPInputStream(new ByteArrayInputStream(render("svgz")))) {
            assertSvg(is.readAllBytes());
        }
    }

    /** The nodes must be the same as when the text of the SVG is parsed, except for the prefix of the ids. */
    @Test
    void svgDocument() throws Exception {
        // without the document type, because a parser downloads its definition
        final String svg = new String(render("svg"), StandardCharsets.UTF_8).replaceFirst("<!DOCTYPE[^>]*>", "");
        final DocumentImpl parsed = (DocumentImpl) InMemoryNodes.parse(svg);
        final List<String> nodes = createDocument("myImage");
        assertTrue(nodes.size() > 10);
        assertEquals(describe(parsed), nodes.stream().map(node -> node.replace("myImage-", "")).toList());

        // all ids have the prefix, and each reference has an id
        final Set<String> ids = find("\\{null}id=([^,\\]]*)", nodes);
        assertFalse(ids.isEmpty());
        assertTrue(ids.stream().allMatch(id -> id.startsWith("myImage-")), ids.toString());
        final Set<String> references = find("url\\(#([^)]*)\\)|href=#([^,\\]]*)", nodes);
        assertTrue(ids.containsAll(references), references.toString());
    }

    @Test
    void svgIdPrefixes() throws Exception {
        final List<String> content = createDocument("content");
        assertTrue(content.toString().matches("(?s).*id=chart-[0-9a-f]{8}-.*"));
        assertEquals(content, createDocument("content"));
        final List<String> random = createDocument("random");
        assertTrue(random.toString().matches("(?s).*id=chart-[0-9a-f]{8}-.*"));
        assertNotEquals(random, createDocument("random"));
    }

    private List<String> createDocument(final String svgIdPrefix) throws Exception {
        final Configuration config = new Configuration();
        config.parse(Map.of("svgIdPrefix", svgIdPrefix));
        return describe(NodeWriter.toDocument(new XQueryContext(), SVGrenderer.createStyledSvg(createChart(config), config)));
    }

    private static Set<String> find(final String pattern, final List<String> nodes) {
        final Set<String> result = new TreeSet<>();
        final Matcher matcher = Pattern.compile(pattern).matcher(nodes.toString());
        while (matcher.find()) {
            result.add(matcher.group(1) != null ? matcher.group(1) : matcher.group(2));
        }
        return result;
    }

    private static List<String> describe(final DocumentImpl document) {
        final List<String> result = new ArrayList<>();
        describe(document.getDocumentElement(), result);
        return result;
    }

    private static void describe(final Node node, final List<String> result) {
        final Set<String> attributes = new TreeSet<>();
        if (node.getAttributes() != null) {
            for (int i = 0; i < node.getAttributes().getLength(); i++) {
                final Node attribute = node.getAttributes().item(i);
                attributes.add("{" + attribute.getNamespaceURI() + "}" + attribute.getNodeName() + "=" + attribute.getNodeValue());
            }
        }
        result.add(node.getNodeType() + " {" + node.getNamespaceURI() + "}" + node.getNodeName() + " " + node.getNodeValue() + " " + attributes);
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            describe(child, result);
        }
        result.add("end");
    }

    private byte[] render(final String imageType) throws Exception {
        final Configuration config = new Configuration();
        return RendererFactory.getRenderer(imageType).render(createChart(config), config).toByteArray();
    }

    private JFreeChart createChart(final Configuration config) throws Exception {
        final XMLStreamReader reader = NodeReader.open(null, InMemoryNodes.example(dataFile));
        final JFreeChart chart = JFreeChartFactory.createJFreeChart(chartType, config, reader);
        assertNotNull(chart);
        return chart;
    }

    private static void assertImage(final byte[] data) throws IOException {
        final BufferedImage image = ImageIO.read(new ByteArrayInputStream(data));
        assertNotNull(image);
        assertEquals(400, image.getWidth());
        assertEquals(300, image.getHeight());
    }

    private static void assertSvg(final byte[] data) {
        final String svg = new String(data, StandardCharsets.UTF_8);
        final Matcher root = Pattern.compile("<svg[^>]*>").matcher(svg);
        assertTrue(root.find());
        assertTrue(root.group().contains("viewBox=\"0 0 400 300\""), root.group());
        assertTrue(root.group().contains(" width=\"400\""), root.group());
        assertTrue(root.group().contains(" height=\"300\""), root.group());
        // Batik puts a line break inside the closing tag
        assertTrue(svg.matches("(?s).*</svg\\s*>\\s*"));
    }
}
