/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.data;

import org.exist.xquery.modules.jfreechart.InMemoryNodes;
import org.exist.xquery.modules.jfreechart.chart.JFreeChartFactory;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.exist.NodeReader;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.general.PieDataset;
import org.jfree.data.xml.DatasetReader;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYZDataset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.xml.stream.XMLStreamReader;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the datasets that are built from chart data.
 */
class DatasetBuilderTest {

    @ParameterizedTest
    @ValueSource(strings = {"piedata.xml", "piedata-advanced.xml", "piedata-ringchart.xml"})
    void pieDatasetEqualsJFreeChartReader(final String file) throws Exception {
        try (final InputStream is = Files.newInputStream(InMemoryNodes.EXAMPLES.resolve(file))) {
            assertEquals(DatasetReader.readPieDatasetFromXML(is), DatasetBuilder.readPieDataset(example(file)));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"categorydata.xml", "categorydata-advanced.xml"})
    void categoryDatasetEqualsJFreeChartReader(final String file) throws Exception {
        try (final InputStream is = Files.newInputStream(InMemoryNodes.EXAMPLES.resolve(file))) {
            assertEquals(DatasetReader.readCategoryDatasetFromXML(is), DatasetBuilder.readCategoryDataset(example(file)));
        }
    }

    @Test
    void xyDataset() throws Exception {
        final XYDataset dataset = DatasetBuilder.readXYDataset(example("xydata.xml"));

        assertEquals(2, dataset.getSeriesCount());
        assertEquals("series 1", dataset.getSeriesKey(0));
        assertEquals("series 2", dataset.getSeriesKey(1));
        assertXY(dataset, 0, new double[][]{{1, 1}, {1.5, 1.5}, {2, 1.5}, {2.5, 1.5}, {3, 1}});
        assertXY(dataset, 1, new double[][]{{1, 2}, {1.75, 1.4}, {2, 1.5}, {2.25, 1.7}, {3, 2}});
    }

    @Test
    void xyzDataset() throws Exception {
        final XYZDataset dataset = DatasetBuilder.readXYZDataset(example("xyzdata.xml"));

        assertEquals(2, dataset.getSeriesCount());
        assertEquals("series 1", dataset.getSeriesKey(0));
        assertXY(dataset, 0, new double[][]{{1, 1.5}, {2, 1.5}, {3, 1.5}});
        assertXY(dataset, 1, new double[][]{{1, 2}, {2, 2}, {3, 2}});
        assertEquals(0.25, dataset.getZValue(0, 1));
        assertEquals(0.5, dataset.getZValue(1, 2));
    }

    @Test
    void seriesOfDifferentLength() throws Exception {
        final XYZDataset dataset = DatasetBuilder.readXYZDataset(parse("""
                <XYZDataset>
                    <Series name="a"><Item><X>1</X><Y>2</Y><Z>3</Z></Item></Series>
                    <Series name="b"/>
                    <Series name="c"><Item><X>1</X><Y>2</Y><Z>3</Z></Item><Item><X>4</X><Y>5</Y><Z>6</Z></Item></Series>
                </XYZDataset>"""));

        assertEquals(1, dataset.getItemCount(0));
        assertEquals(0, dataset.getItemCount(1));
        assertEquals(2, dataset.getItemCount(2));
    }

    @Test
    void textIsReadCompletely() throws Exception {
        final PieDataset<String> dataset = DatasetBuilder.readPieDataset(parse("""
                <?xml-stylesheet href="x"?><!-- before -->
                <PieDataset><!-- c --><?pi x?>
                    <Item id="1"><Key>R&amp;D <!-- c -->caf\u00e9<![CDATA[ <1>]]></Key><Value> 1<!-- c -->2.5 </Value></Item>
                </PieDataset>""".strip()));

        assertEquals(List.of("R&D caf\u00e9 <1>"), dataset.getKeys());
        assertEquals(12.5, dataset.getValue(0));
    }

    @Test
    void namespaceAndOtherAttributesAreAllowed() throws Exception {
        final CategoryDataset dataset = DatasetBuilder.readCategoryDataset(parse("""
                <c:CategoryDataset xmlns:c="http://example.org"><c:Series id="1" name="s">
                    <c:Item><c:Key>k</c:Key><c:Value>1</c:Value></c:Item>
                </c:Series></c:CategoryDataset>"""));

        assertEquals(1.0, dataset.getValue("s", "k"));
    }

    @Test
    void valuesThatAreNotNumbersAreMissingValues() throws Exception {
        final CategoryDataset category = DatasetBuilder.readCategoryDataset(parse("""
                <CategoryDataset><Series name="s">
                    <Item><Key>empty</Key><Value/></Item>
                    <Item><Key>text</Key><Value>n/a</Value></Item>
                    <Item><Key>nan</Key><Value>NaN</Value></Item>
                </Series></CategoryDataset>"""));
        assertEquals(List.of("empty", "text", "nan"), category.getColumnKeys());
        for (int column = 0; column < 3; column++) {
            assertNull(category.getValue(0, column));
        }

        final XYDataset xy = DatasetBuilder.readXYDataset(parse("""
                <XYDataset><Series name="s">
                    <Item><X>1</X><Y>5</Y></Item><Item><X>2</X><Y/></Item><Item><X>3</X></Item>
                </Series></XYDataset>"""));
        assertEquals(3, xy.getItemCount(0));
        assertEquals(5.0, xy.getY(0, 0));
        assertNull(xy.getY(0, 1));
        assertNull(xy.getY(0, 2));
    }

    @Test
    void emptyDatasets() throws Exception {
        assertEquals(0, DatasetBuilder.readPieDataset(parse("<PieDataset/>")).getItemCount());
        assertEquals(0, DatasetBuilder.readCategoryDataset(parse("<CategoryDataset/>")).getRowCount());
        assertEquals(0, DatasetBuilder.readXYDataset(parse("<XYDataset/>")).getSeriesCount());
        assertEquals(0, DatasetBuilder.readXYZDataset(parse("<XYZDataset/>")).getSeriesCount());
    }

    @Test
    void unknownElementsInPieDatasetAreIgnored() throws Exception {
        assertEquals(1, DatasetBuilder.readPieDataset(parse("""
                <PieDataset><meta><Item/></meta><Item><Key>k</Key><Value>1</Value></Item></PieDataset>""")).getItemCount());
    }

    @Test
    void invalidDataIsReported() {
        assertInvalid("Expected <CategoryDataset> in the chart data, but found <PieDataset>.", "BarChart",
                "<PieDataset/>");
        assertInvalid("Expected <Series> in the chart data, but found <Item>.", "XYLineChart",
                "<XYDataset><Item/></XYDataset>");
        assertInvalid("Expected <X> or <Y> in the chart data, but found <Z>.", "XYLineChart",
                "<XYDataset><Series name='s'><Item><Z>1</Z></Item></Series></XYDataset>");
        assertInvalid("Attribute 'name' is missing on <Series>.", "BarChart",
                "<CategoryDataset><Series/></CategoryDataset>");
        assertInvalid("Element <Key> is missing in <Item>.", "PieChart",
                "<PieDataset><Item><Value>1</Value></Item></PieDataset>");
        assertInvalid("Unexpected element <b> in <Key>.", "PieChart",
                "<PieDataset><Item><Key><b>k</b></Key><Value>1</Value></Item></PieDataset>");
        assertInvalid("Value 'x' of <Z> is not a number.", "BubbleChart",
                "<XYZDataset><Series name='s'><Item><X>1</X><Y>1</Y><Z>x</Z></Item></Series></XYZDataset>");
    }

    private static void assertInvalid(final String message, final String chartType, final String xml) {
        final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> JFreeChartFactory.createJFreeChart(chartType, new Configuration(), parse(xml)));
        assertEquals(message, ex.getMessage());
    }

    private static void assertXY(final XYDataset dataset, final int series, final double[][] expected) {
        assertEquals(expected.length, dataset.getItemCount(series));
        for (int item = 0; item < expected.length; item++) {
            assertEquals(expected[item][0], dataset.getXValue(series, item));
            assertEquals(expected[item][1], dataset.getYValue(series, item));
        }
    }

    private static XMLStreamReader example(final String file) throws Exception {
        return NodeReader.open(null, InMemoryNodes.example(file));
    }

    private static XMLStreamReader parse(final String xml) throws Exception {
        return NodeReader.open(null, InMemoryNodes.parse(xml));
    }
}
