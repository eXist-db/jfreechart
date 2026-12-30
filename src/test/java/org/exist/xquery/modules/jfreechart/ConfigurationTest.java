/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.exist.xquery.modules.jfreechart.render.PNGrenderer;
import org.exist.xquery.modules.jfreechart.render.RendererFactory;
import org.exist.xquery.modules.jfreechart.render.SVGZrenderer;
import org.exist.xquery.value.FunctionParameterSequenceType;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.SpiderWebPlot;
import org.jfree.chart.plot.XYPlot;
import org.junit.Test;

import java.awt.Color;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Tests how the chart type and the configuration are applied to the chart.
 */
public class ConfigurationTest {

    @Test
    public void unknownChartType() {
        final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> createChart("PieChrt", "piedata.xml", ""));
        assertTrue(ex.getMessage(), ex.getMessage().startsWith("Unknown chart type 'PieChrt'. Supported chart types: "));
    }

    @Test
    public void imageTypes() {
        assertTrue(RendererFactory.getRenderer(null) instanceof SVGZrenderer);
        assertTrue(RendererFactory.getRenderer(new Configuration().getImageType()) instanceof SVGZrenderer);
        assertTrue(RendererFactory.getRenderer("png") instanceof PNGrenderer);
        assertTrue(RendererFactory.getRenderer("SvgZ") instanceof SVGZrenderer);
        final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> RendererFactory.getRenderer("gif"));
        assertEquals("Unknown image type 'gif'. Supported image types: png jpg svg svgz.", ex.getMessage());
    }

    @Test
    public void titleColor() throws Exception {
        assertNull(createChart("BarChart", "categorydata.xml", "<titleColor>red</titleColor>").getTitle());
        assertEquals(Color.RED, createChart("BarChart", "categorydata.xml",
                "<title>t</title><titleColor>red</titleColor>").getTitle().getPaint());
    }

    @Test
    public void spiderWebChartBounds() throws Exception {
        final JFreeChart chart = createChart("SpiderWebChart", "categorydata.xml",
                "<rangeLowerBound>1</rangeLowerBound><rangeUpperBound>90</rangeUpperBound>");
        assertEquals(90, ((SpiderWebPlot) chart.getPlot()).getMaxValue(), 0);
        createChart("SpiderWebChart", "categorydata.xml", "<rangeLowerBound>1</rangeLowerBound>");
    }

    @Test
    public void barChartWithNumbers() throws Exception {
        final XYPlot plot = createChart("XYBarChart", "xydata.xml", "").getXYPlot();
        assertTrue(plot.getDomainAxis() instanceof NumberAxis);
    }

    @Test
    public void gridlinesAreVisibleOnTheBackground() throws Exception {
        for (final String[] type : new String[][]{{"XYLineChart", "xydata.xml"}, {"BarChart", "categorydata.xml"}}) {
            assertEquals(Color.LIGHT_GRAY, gridlineColor(createChart(type[0], type[1], "")));
            assertEquals(Color.WHITE, gridlineColor(createChart(type[0], type[1],
                    "<plotBackgroundColor>gray</plotBackgroundColor>")));
        }
    }

    @Test
    public void documentedParametersExist() {
        final String description = ((FunctionParameterSequenceType) JFreeCharting.signatures[0].getArgumentTypes()[1]).getDescription();
        final Set<String> names = new TreeSet<>();
        final Matcher matcher = Pattern.compile("[a-z][A-Za-z]+").matcher(
                description.substring(description.indexOf("Supported parameters:") + 21).replaceAll("\\(.*?\\)", ""));
        while (matcher.find()) {
            names.add(matcher.group());
        }
        assertTrue(names.contains("tableOrder"));

        for (final String name : names) {
            try {
                createChart("BarChart", "categorydata.xml", "<" + name + ">1</" + name + ">");
            } catch (final Exception ex) {
                // the value may be wrong, but the name must be known
                assertFalse(name, ex.getMessage().contains("Unexpected key"));
            }
        }
    }

    private static Object gridlineColor(final JFreeChart chart) {
        return chart.getPlot() instanceof final XYPlot plot ? plot.getRangeGridlinePaint() : chart.getCategoryPlot().getRangeGridlinePaint();
    }

    private static JFreeChart createChart(final String chartType, final String data, final String options) throws Exception {
        final Configuration config = new Configuration();
        config.parse(NodeReader.getElement(InMemoryNodes.parse("<configuration>" + options + "</configuration>")));
        return JFreeChartFactory.createJFreeChart(chartType, config, NodeReader.open(null, InMemoryNodes.example(data)));
    }
}
