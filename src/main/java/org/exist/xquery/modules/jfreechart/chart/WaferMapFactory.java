/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.chart;

import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.style.SeriesColors;
import org.jfree.chart.LegendItem;
import org.jfree.chart.LegendItemCollection;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.PlotState;
import org.jfree.chart.plot.WaferMapPlot;
import org.jfree.chart.renderer.WaferMapRenderer;
import org.jfree.data.general.WaferMapDataset;
import org.jfree.data.xy.XYZDataset;
import org.jspecify.annotations.Nullable;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Creates the plot for a wafer map: X and Y are the position of a chip, the color depends on Z.
 */
final class WaferMapFactory {

    private static final int MAX_CHIPS = 1000;

    private WaferMapFactory() {
    }

    static WaferMapPlot createWaferMapPlot(final XYZDataset data, final Configuration config) {
        final WaferMapDataset dataset = createDataset(data);
        return new Plot(dataset, new Renderer(dataset, SeriesColors.getSeriesColors(config)));
    }

    /**
     * Convert the dataset. The position of the first chip does not matter: JFreeChart draws one column and one row of
     * empty chips around the others when X starts at 1 and Y at 0.
     */
    private static WaferMapDataset createDataset(final XYZDataset data) {
        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (int series = 0; series < data.getSeriesCount(); series++) {
            for (int item = 0; item < data.getItemCount(series); item++) {
                final double x = data.getXValue(series, item);
                final double y = data.getYValue(series, item);
                if (x != Math.rint(x) || y != Math.rint(y)) {
                    throw new IllegalArgumentException("The position of a chip must be a whole number, but found <X> " + x + " and <Y> " + y + ".");
                }
                minX = Math.min(minX, x);
                minY = Math.min(minY, y);
                maxX = Math.max(maxX, x);
                maxY = Math.max(maxY, y);
            }
        }
        if (minX > maxX) {
            return new WaferMapDataset(0, 0);
        }
        // also the case for infinite values
        if (!(maxX - minX < MAX_CHIPS && maxY - minY < MAX_CHIPS)) {
            throw new IllegalArgumentException("A wafer can have at most " + MAX_CHIPS + " rows and columns of chips.");
        }

        final WaferMapDataset dataset = new WaferMapDataset((int) (maxX - minX) + 1, (int) (maxY - minY) + 1);
        final TreeSet<Integer> positions = new TreeSet<>();
        for (int series = 0; series < data.getSeriesCount(); series++) {
            for (int item = 0; item < data.getItemCount(series); item++) {
                final int x = (int) (data.getXValue(series, item) - minX);
                final int y = (int) (data.getYValue(series, item) - minY);
                if (!positions.add(x * MAX_CHIPS + y)) {
                    throw new IllegalArgumentException("There is more than one <Item> for the chip with <X> "
                            + data.getXValue(series, item) + " and <Y> " + data.getYValue(series, item) + ".");
                }
                dataset.addValue(data.getZValue(series, item), Integer.valueOf(x + 1), Integer.valueOf(y));
            }
        }
        return dataset;
    }

    private static final class Plot extends WaferMapPlot {

        private Plot(final WaferMapDataset dataset, final WaferMapRenderer renderer) {
            super(dataset, renderer);
        }

        @Override
        public void draw(final Graphics2D g2, final Rectangle2D area, final @Nullable Point2D anchor, final @Nullable PlotState state, final @Nullable PlotRenderingInfo info) {
            // JFreeChart does not calculate the size of the chips when the area is a square
            final Rectangle2D trimmed = getInsets().createInsetRectangle(area);
            if (trimmed.getWidth() == trimmed.getHeight()) {
                area.setRect(area.getX(), area.getY(), area.getWidth(), area.getHeight() - 0.01);
            }
            super.draw(g2, area, anchor, state, info);
        }
    }

    /**
     * Each value has its own color, unless there are more values than colors: then each color is used for a range.
     * The renderer of JFreeChart does not have default colors, and its legend is not sorted.
     */
    static final class Renderer extends WaferMapRenderer {

        private static final int DEFAULT_COLORS = 6;
        private static final Color LOWEST = new Color(198, 219, 239);
        private static final Color HIGHEST = new Color(8, 48, 107);

        private final List<Double> values = new ArrayList<>();
        private final List<Color> colors;

        private Renderer(final WaferMapDataset dataset, final List<Color> configuredColors) {
            super(DEFAULT_COLORS, POSITION_INDEX);
            for (final Object value : dataset.getUniqueValues()) {
                values.add(((Number) value).doubleValue());
            }
            colors = configuredColors.isEmpty() ? createColors(Math.min(values.size(), DEFAULT_COLORS)) : configuredColors;
        }

        private static List<Color> createColors(final int count) {
            final List<Color> result = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                final double fraction = count == 1 ? 1 : (double) i / (count - 1);
                result.add(new Color(
                        mix(LOWEST.getRed(), HIGHEST.getRed(), fraction),
                        mix(LOWEST.getGreen(), HIGHEST.getGreen(), fraction),
                        mix(LOWEST.getBlue(), HIGHEST.getBlue(), fraction)));
            }
            return result;
        }

        private static int mix(final int from, final int to, final double fraction) {
            return (int) Math.round(from + (to - from) * fraction);
        }

        private boolean hasRanges() {
            return values.size() > colors.size();
        }

        private double getLowerBound(final int index) {
            final double minimum = values.get(0);
            final double maximum = values.get(values.size() - 1);
            return minimum + (maximum - minimum) * index / colors.size();
        }

        @Override
        public Paint getChipColor(final Number value) {
            if (!hasRanges()) {
                return colors.get(values.indexOf(value.doubleValue()));
            }
            int index = colors.size() - 1;
            while (index > 0 && value.doubleValue() < getLowerBound(index)) {
                index--;
            }
            return colors.get(index);
        }

        @Override
        public LegendItemCollection getLegendCollection() {
            final NumberFormat format = new DecimalFormat("0.##");
            final LegendItemCollection items = new LegendItemCollection();
            for (int i = 0; i < Math.min(values.size(), colors.size()); i++) {
                final String label = hasRanges()
                        ? format.format(getLowerBound(i)) + " - " + format.format(getLowerBound(i + 1))
                        : format.format(values.get(i));
                items.add(new LegendItem(label, null, null, null, new Rectangle2D.Double(-4, -4, 8, 8), colors.get(i)));
            }
            return items;
        }
    }
}
