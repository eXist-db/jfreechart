/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.chart;

import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.style.SeriesColors;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.needle.PointerNeedle;
import org.jfree.chart.plot.CompassPlot;
import org.jfree.chart.plot.MeterPlot;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.PlotState;
import org.jfree.chart.plot.ThermometerPlot;
import org.jfree.chart.plot.dial.DialBackground;
import org.jfree.chart.plot.dial.DialCap;
import org.jfree.chart.plot.dial.DialPlot;
import org.jfree.chart.plot.dial.DialPointer;
import org.jfree.chart.plot.dial.DialTextAnnotation;
import org.jfree.chart.plot.dial.DialValueIndicator;
import org.jfree.chart.plot.dial.StandardDialFrame;
import org.jfree.chart.plot.dial.StandardDialScale;
import org.jfree.data.Range;
import org.jfree.data.general.ValueDataset;
import org.jspecify.annotations.Nullable;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.util.List;

/**
 * Creates the plots that show one value.
 *
 * <p>The scale runs from rangeLowerBound (default 0) to rangeUpperBound (default 100), the valueAxisLabel is the unit and
 * the first of the seriesColors is used for the pointer.</p>
 */
final class GaugeFactory {

    private static final String NUMBER_FORMAT = "0.##########";
    private static final Color DEFAULT_COLOR = new Color(200, 0, 0);

    private GaugeFactory() {
    }

    static Plot createDialPlot(final ValueDataset dataset, final Configuration config) {
        final Range range = getRange(config);
        final Color color = getColor(config);

        final DialPlot plot = new RoundDialPlot(dataset);
        plot.setBackground(new DialBackground(Color.WHITE));
        plot.setDialFrame(new StandardDialFrame());

        final StandardDialScale scale = new StandardDialScale(range.getLowerBound(), range.getUpperBound(), -120, -300, getTickSize(range), 4);
        scale.setTickRadius(0.88);
        scale.setTickLabelOffset(0.15);
        scale.setTickLabelFormatter(new DecimalFormat(NUMBER_FORMAT));
        scale.setTickLabelPaint(Color.BLACK);
        plot.addScale(0, scale);

        if (config.getValueAxisLabel() != null) {
            final DialTextAnnotation label = new DialTextAnnotation(config.getValueAxisLabel());
            label.setFont(new Font("SansSerif", Font.BOLD, 14));
            // below the value
            label.setRadius(0.5);
            label.setAngle(-90);
            plot.addLayer(label);
        }

        final DialValueIndicator indicator = new DialValueIndicator();
        // this value determines the width of the indicator
        indicator.setTemplateValue(range.getUpperBound());
        indicator.setNumberFormat(new DecimalFormat(NUMBER_FORMAT));
        indicator.setOutlinePaint(Color.GRAY);
        plot.addLayer(indicator);

        final DialPointer.Pointer pointer = new DialPointer.Pointer();
        pointer.setFillPaint(color);
        plot.addPointer(pointer);
        plot.setCap(new DialCap());
        return plot;
    }

    static Plot createMeterPlot(final ValueDataset dataset, final Configuration config) {
        final Range range = getRange(config);

        final MeterPlot plot = new MeterPlot(dataset);
        plot.setRange(range);
        plot.setTickSize(getTickSize(range));
        plot.setTickLabelsVisible(true);
        plot.setUnits(config.getValueAxisLabel() == null ? "" : config.getValueAxisLabel());
        plot.setDialBackgroundPaint(Color.WHITE);
        plot.setDialOutlinePaint(Color.GRAY);
        plot.setTickLabelPaint(Color.BLACK);
        plot.setTickPaint(Color.GRAY);
        plot.setValuePaint(Color.BLACK);
        plot.setNeedlePaint(getColor(config));
        return plot;
    }

    static Plot createThermometerPlot(final ValueDataset dataset, final Configuration config) {
        final Range range = getRange(config);

        final ThermometerPlot plot = new ThermometerPlot(dataset);
        plot.setRange(range.getLowerBound(), range.getUpperBound());
        // JFreeChart only supports temperatures as unit
        plot.setUnits(ThermometerPlot.UNITS_NONE);
        plot.getRangeAxis().setLabel(config.getValueAxisLabel());
        plot.setThermometerPaint(Color.GRAY);
        plot.setUseSubrangePaint(false);
        // do not show the marks of the default ranges
        for (final int subrange : new int[]{ThermometerPlot.NORMAL, ThermometerPlot.WARNING, ThermometerPlot.CRITICAL}) {
            plot.setSubrange(subrange, Double.NaN, Double.NaN);
        }
        plot.setMercuryPaint(getColor(config));
        return plot;
    }

    /**
     * The value is a number of degrees, clockwise from north.
     */
    static Plot createCompassPlot(final ValueDataset dataset, final Configuration config) {
        final CompassPlot plot = new CompassPlot(dataset);
        plot.setSeriesNeedle(0, new PointerNeedle());
        plot.setSeriesPaint(0, getColor(config));
        plot.setSeriesOutlinePaint(0, Color.GRAY);
        plot.setRosePaint(Color.LIGHT_GRAY);
        plot.setRoseHighlightPaint(Color.GRAY);
        return plot;
    }

    private static Range getRange(final Configuration config) {
        final double lower = config.getRangeLowerBound() == null ? 0 : config.getRangeLowerBound();
        final double upper = config.getRangeUpperBound() == null ? 100 : config.getRangeUpperBound();
        if (!(lower < upper)) {
            throw new IllegalArgumentException("The rangeLowerBound (" + lower + ") must be less than the rangeUpperBound (" + upper + ").");
        }
        return new Range(lower, upper);
    }

    /**
     * Get a round number that gives at most 10 intervals.
     */
    private static double getTickSize(final Range range) {
        return NumberAxis.createStandardTickUnits().getCeilingTickUnit(range.getLength() / 10).getSize();
    }

    /**
     * A dial that is always a circle, by default it is stretched to the size of the image.
     */
    private static final class RoundDialPlot extends DialPlot {

        private RoundDialPlot(final ValueDataset dataset) {
            super(dataset);
        }

        @Override
        public void draw(final Graphics2D g2, final Rectangle2D area, final @Nullable Point2D anchor, final @Nullable PlotState parentState, final @Nullable PlotRenderingInfo info) {
            final double size = Math.min(area.getWidth(), area.getHeight());
            super.draw(g2, new Rectangle2D.Double(area.getCenterX() - size / 2, area.getCenterY() - size / 2, size, size), anchor, parentState, info);
        }
    }

    private static Color getColor(final Configuration config) {
        final List<Color> colors = SeriesColors.getSeriesColors(config);
        return colors.isEmpty() ? DEFAULT_COLOR : colors.get(0);
    }
}
