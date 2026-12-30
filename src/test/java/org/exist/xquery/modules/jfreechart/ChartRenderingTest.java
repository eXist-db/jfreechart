/*
 *  eXist Open Source Native XML Database
 *  Copyright (C) 2026 The eXist-db Project
 *  http://exist-db.org
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU Lesser General Public License
 *  as published by the Free Software Foundation; either version 2
 *  of the License, or (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU Lesser General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public
 *  License along with this library; if not, write to the Free Software
 *  Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA  02110-1301  USA
 */
package org.exist.xquery.modules.jfreechart;

import org.exist.xquery.modules.jfreechart.render.RendererFactory;
import org.jfree.chart.JFreeChart;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPInputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Renders the example datasets as each chart type, in each image format.
 */
@RunWith(Parameterized.class)
public class ChartRenderingTest {

    private static final Path EXAMPLES = Path.of("src/main/xar-resources/examples");

    @Parameters(name = "{0}")
    public static Object[][] chartTypes() {
        return new Object[][]{
                {"AreaChart", "categorydata.xml"},
                {"BarChart", "categorydata.xml"},
                {"LineChart", "categorydata.xml"},
                {"MultiplePieChart", "categorydata.xml"},
                {"MultiplePieChart3D", "categorydata.xml"},
                {"SpiderWebChart", "categorydata.xml"},
                {"StackedAreaChart", "categorydata.xml"},
                {"StackedBarChart", "categorydata.xml"},
                {"WaterfallChart", "categorydata.xml"},
                {"PieChart", "piedata.xml"},
                {"PieChart3D", "piedata.xml"},
                {"RingChart", "piedata.xml"},
                {"ScatterPlot", "xydata.xml"},
                {"XYAreaChart", "xydata.xml"},
                {"XYBarChart", "xydata.xml"},
                {"XYLineChart", "xydata.xml"},
                {"BubbleChart", "xyzdata.xml"},
        };
    }

    @Parameter
    public String chartType;

    @Parameter(1)
    public String dataFile;

    @Test
    public void png() throws Exception {
        assertImage(render("png"));
    }

    @Test
    public void jpg() throws Exception {
        assertImage(render("jpg"));
    }

    @Test
    public void svg() throws Exception {
        assertSvg(render("svg"));
    }

    @Test
    public void svgz() throws Exception {
        try (InputStream is = new GZIPInputStream(new ByteArrayInputStream(render("svgz")))) {
            assertSvg(is.readAllBytes());
        }
    }

    private byte[] render(final String imageType) throws Exception {
        final Configuration config = new Configuration();
        try (InputStream is = Files.newInputStream(EXAMPLES.resolve(dataFile))) {
            final JFreeChart chart = JFreeChartFactory.createJFreeChart(chartType, config, is);
            assertNotNull(chart);
            return RendererFactory.getRenderer(imageType).render(chart, config);
        }
    }

    private static void assertImage(final byte[] data) throws IOException {
        final BufferedImage image = ImageIO.read(new ByteArrayInputStream(data));
        assertNotNull(image);
        assertEquals(400, image.getWidth());
        assertEquals(300, image.getHeight());
    }

    private static void assertSvg(final byte[] data) {
        final String svg = new String(data, StandardCharsets.UTF_8);
        assertTrue(svg.contains("<svg"));
        // Batik puts a line break inside the closing tag
        assertTrue(svg.matches("(?s).*</svg\\s*>\\s*"));
    }
}
