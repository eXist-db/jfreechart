/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.data;

import org.jfree.data.xy.IntervalXYDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYIntervalSeries;
import org.jfree.data.xy.XYIntervalSeriesCollection;
import org.jspecify.annotations.Nullable;

import java.util.TreeSet;
import java.util.function.ToDoubleBiFunction;

/**
 * Calculates sizes that JFreeChart needs, but that are not in the chart data.
 */
public final class IntervalFactory {

    private static final double BAR_WIDTH = 0.8;

    private IntervalFactory() {
    }

    /**
     * Get the smallest distance between the different values of a dataset, 1 when there is only one value.
     *
     * @param value Function to get a value for the index of a series and an item
     */
    public static double getSmallestDistance(final XYDataset dataset, final ToDoubleBiFunction<Integer, Integer> value) {
        final TreeSet<Double> values = new TreeSet<>();
        for (int series = 0; series < dataset.getSeriesCount(); series++) {
            for (int item = 0; item < dataset.getItemCount(series); item++) {
                values.add(value.applyAsDouble(series, item));
            }
        }
        double distance = Double.POSITIVE_INFINITY;
        Double previous = null;
        for (final Double current : values) {
            if (previous != null) {
                distance = Math.min(distance, current - previous);
            }
            previous = current;
        }
        return Double.isInfinite(distance) ? 1 : distance;
    }

    /**
     * Get the width for bars.
     *
     * @param fraction Part of the distance between the X values, null for the default that has some space between the bars.
     */
    public static double getBarWidth(final XYDataset dataset, final @Nullable Double fraction) {
        return getSmallestDistance(dataset, dataset::getXValue) * (fraction == null ? BAR_WIDTH : fraction);
    }

    /**
     * Add a width to the X values, for the width of the bars.
     */
    public static IntervalXYDataset addWidth(final IntervalXYDataset source, final @Nullable Double fraction) {
        final double margin = getBarWidth(source, fraction) / 2;
        final XYIntervalSeriesCollection dataset = new XYIntervalSeriesCollection();
        for (int i = 0; i < source.getSeriesCount(); i++) {
            final XYIntervalSeries series = new XYIntervalSeries(source.getSeriesKey(i));
            for (int item = 0; item < source.getItemCount(i); item++) {
                final double x = source.getXValue(i, item);
                series.add(x, x - margin, x + margin, source.getYValue(i, item), source.getStartYValue(i, item), source.getEndYValue(i, item));
            }
            dataset.addSeries(series);
        }
        return dataset;
    }
}
