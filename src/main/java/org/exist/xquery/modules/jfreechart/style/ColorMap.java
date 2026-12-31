/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.style;

import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.data.IntervalFactory;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.renderer.PaintScale;
import org.jfree.chart.renderer.xy.XYBlockRenderer;
import org.jfree.chart.renderer.xy.XYShapeRenderer;
import org.jfree.chart.title.PaintScaleLegend;
import org.jfree.chart.ui.RectangleEdge;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.data.xy.XYZDataset;
import org.jspecify.annotations.Nullable;

import java.awt.Color;
import java.awt.Paint;
import java.awt.geom.Ellipse2D;
import java.util.Arrays;
import java.util.List;

/**
 * The renderer and the legend for charts with colors that depend on the Z values.
 */
public final class ColorMap {

    private static final Color LOWEST = new Color(222, 235, 247);
    private static final Color HIGHEST = new Color(8, 48, 107);

    private final XYZDataset dataset;
    private final ColorScale scale;

    public ColorMap(final XYZDataset dataset, final Configuration config) {
        this.dataset = dataset;
        this.scale = createScale(dataset, SeriesColors.getSeriesColors(config));
    }

    public XYBlockRenderer createBlockRenderer() {
        final XYBlockRenderer renderer = new XYBlockRenderer();
        // the blocks touch each other
        renderer.setBlockWidth(IntervalFactory.getSmallestDistance(dataset, dataset::getXValue));
        renderer.setBlockHeight(IntervalFactory.getSmallestDistance(dataset, dataset::getYValue));
        renderer.setPaintScale(scale);
        return renderer;
    }

    public XYShapeRenderer createShapeRenderer() {
        final XYShapeRenderer renderer = new XYShapeRenderer();
        renderer.setPaintScale(scale);
        renderer.setDefaultShape(new Ellipse2D.Double(-5, -5, 10, 10));
        renderer.setAutoPopulateSeriesShape(false);
        return renderer;
    }

    /**
     * @param example Axis with the fonts and the colors to use
     */
    public PaintScaleLegend createLegend(final @Nullable String label, final ValueAxis example) {
        final NumberAxis axis = new NumberAxis(label);
        axis.setLabelFont(example.getLabelFont());
        axis.setLabelPaint(example.getLabelPaint());
        axis.setTickLabelFont(example.getTickLabelFont());
        axis.setTickLabelPaint(example.getTickLabelPaint());

        final PaintScaleLegend legend = new PaintScaleLegend(scale, axis);
        legend.setPosition(RectangleEdge.RIGHT);
        legend.setMargin(new RectangleInsets(20, 10, 40, 10));
        legend.setStripWidth(15);
        legend.setBackgroundPaint(null);
        return legend;
    }

    private static ColorScale createScale(final XYZDataset dataset, final List<Color> configured) {
        double minimum = Double.POSITIVE_INFINITY;
        double maximum = Double.NEGATIVE_INFINITY;
        for (int series = 0; series < dataset.getSeriesCount(); series++) {
            for (int item = 0; item < dataset.getItemCount(series); item++) {
                minimum = Math.min(minimum, dataset.getZValue(series, item));
                maximum = Math.max(maximum, dataset.getZValue(series, item));
            }
        }
        if (minimum > maximum) {
            // no data
            minimum = 0;
            maximum = 1;
        } else if (minimum == maximum) {
            // the legend needs a range
            minimum -= 0.5;
            maximum += 0.5;
        }

        final List<Color> colors;
        if (configured.isEmpty()) {
            colors = Arrays.asList(LOWEST, HIGHEST);
        } else if (configured.size() == 1) {
            colors = Arrays.asList(Color.WHITE, configured.get(0));
        } else {
            colors = configured;
        }
        return new ColorScale(minimum, maximum, colors);
    }

    /**
     * Fades from one color to the next one.
     */
    static final class ColorScale implements PaintScale {
        private final double minimum;
        private final double maximum;
        private final List<Color> colors;

        ColorScale(final double minimum, final double maximum, final List<Color> colors) {
            this.minimum = minimum;
            this.maximum = maximum;
            this.colors = colors;
        }

        @Override
        public double getLowerBound() {
            return minimum;
        }

        @Override
        public double getUpperBound() {
            return maximum;
        }

        @Override
        public Paint getPaint(final double value) {
            final double fraction = Math.max(0, Math.min(1, (value - minimum) / (maximum - minimum)));
            final double position = fraction * (colors.size() - 1);
            final int index = Math.min((int) position, colors.size() - 2);
            final Color from = colors.get(index);
            final Color to = colors.get(index + 1);
            return new Color(
                    mix(from.getRed(), to.getRed(), position - index),
                    mix(from.getGreen(), to.getGreen(), position - index),
                    mix(from.getBlue(), to.getBlue(), position - index));
        }

        private static int mix(final int from, final int to, final double fraction) {
            return (int) Math.round(from + (to - from) * fraction);
        }
    }
}
