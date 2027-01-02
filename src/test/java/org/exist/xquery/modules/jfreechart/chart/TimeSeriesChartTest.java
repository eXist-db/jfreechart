/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.chart;

import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.InMemoryNodes;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.data.DatasetBuilder;
import org.exist.xquery.modules.jfreechart.exist.NodeReader;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.XYDataset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.Color;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the dates of the time series chart.
 */
class TimeSeriesChartTest {

    @ParameterizedTest
    @CsvSource(ignoreLeadingAndTrailingWhitespace = false, value = {
            "2026-12-30T10:00:00Z,2026-12-30T10:00:00Z,Europe/Amsterdam",
            "2026-12-30T09:00:00Z,2026-12-30T10:00:00+01:00,America/New_York",
            "2026-12-30T10:00:00.123Z, 2026-12-30T10:00:00.123Z ,UTC",
            "2026-12-29T23:00:00Z,2026-12-30+01:00,UTC"})
    void datesWithTimeZone(final Instant expected, final String date, final String timeZone) throws Exception {
        assertEquals(expected.toEpochMilli(), read(date, timeZone));
    }

    @ParameterizedTest
    @CsvSource(textBlock = """
            2026-12-30T10:00:00Z, 2026-12-30T10:00:00, UTC
            2026-12-30T09:00:00Z, 2026-12-30T10:00:00, Europe/Amsterdam
            # daylight saving time
            2026-07-01T08:00:00Z, 2026-07-01T10:00:00, Europe/Amsterdam
            2026-06-30T22:00:00Z, 2026-07-01,          Europe/Amsterdam
            """)
    void datesWithoutTimeZoneUseTheConfiguredOne(final Instant expected, final String date, final String timeZone) throws Exception {
        assertEquals(expected.toEpochMilli(), read(date, timeZone));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1", "1767088800000", "2026", "10:00:00", "30-12-2026", "2026-13-01", "2026-02-30"})
    void invalidDates(final String date) {
        final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> read(date, "UTC"));
        assertEquals("Value '" + date + "' of <X> is not a xs:dateTime or xs:date.", ex.getMessage());
    }

    @Test
    void itemsAreSortedAndMissingValuesAreKept() throws Exception {
        final XYDataset dataset = DatasetBuilder.readTimeSeriesDataset(NodeReader.open(null, InMemoryNodes.parse("""
                <XYDataset><Series name="s">
                    <Item><X>2026-12-31</X><Y>2</Y></Item>
                    <Item><X>2026-12-30</X><Y/></Item>
                    <Item><X>2026-12-29</X><Y>1</Y></Item>
                </Series></XYDataset>""")), TimeZone.getTimeZone("UTC"));

        assertEquals(1.0, dataset.getY(0, 0));
        assertNull(dataset.getY(0, 1));
        assertEquals(2.0, dataset.getY(0, 2));
    }

    @Test
    void defaultConfiguration() throws Exception {
        final XYPlot plot = createChart(Map.of()).getXYPlot();
        final DateAxis axis = (DateAxis) plot.getDomainAxis();

        assertEquals("UTC", axis.getTimeZone().getID());
        assertNull(axis.getDateFormatOverride());
        assertEquals(PlotOrientation.VERTICAL, plot.getOrientation());
        assertTrue(axis.getRange().contains(Instant.parse("2026-12-30T00:00:00Z").toEpochMilli()));
        assertTrue(axis.getRange().getLength() < 24 * 60 * 60 * 1000);
    }

    @Test
    void timeAxisConfiguration() throws Exception {
        final XYPlot plot = createChart(Map.of("timeAxisLabel", "When", "timeAxisColor", "red", "valueAxisLabel", "What", "valueAxisColor", "blue",
                "timeZone", "Europe/Amsterdam", "dateFormat", "yyyy-MM-dd HH:mm", "domainLowerMargin", 0.1, "domainUpperMargin", 0.2)).getXYPlot();
        final DateAxis axis = (DateAxis) plot.getDomainAxis();

        assertEquals("When", axis.getLabel());
        assertEquals(Color.RED, axis.getLabelPaint());
        assertEquals("What", plot.getRangeAxis().getLabel());
        assertEquals(Color.BLUE, plot.getRangeAxis().getLabelPaint());
        assertEquals("Europe/Amsterdam", axis.getTimeZone().getID());
        assertEquals("2026-12-30 11:00", axis.getDateFormatOverride().format(Date.from(Instant.parse("2026-12-30T10:00:00Z"))));
        assertEquals(0.1, axis.getLowerMargin());
        assertEquals(0.2, axis.getUpperMargin());
    }

    @Test
    void invalidConfiguration() {
        assertThrows(XPathException.class, () -> createChart(Map.of("timeZone", "Europe/Nowhere")));
        assertThrows(XPathException.class, () -> createChart(Map.of("dateFormat", "foo")));
    }

    private static JFreeChart createChart(final Map<String, ?> options) throws Exception {
        final Configuration config = new Configuration();
        config.parse(options);
        return JFreeChartFactory.createJFreeChart("TimeSeriesChart", config,
                NodeReader.open(null, InMemoryNodes.example("timeseriesdata.xml")));
    }

    private static long read(final String date, final String timeZone) throws Exception {
        return (long) DatasetBuilder.readTimeSeriesDataset(NodeReader.open(null, InMemoryNodes.parse(
                "<XYDataset><Series name='s'><Item><X>" + date + "</X><Y>1</Y></Item></Series></XYDataset>")),
                TimeZone.getTimeZone(timeZone)).getXValue(0, 0);
    }
}
