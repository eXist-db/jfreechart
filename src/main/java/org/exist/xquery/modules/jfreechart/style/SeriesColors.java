/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.style;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.config.Colour;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.SpiderWebPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.AbstractRenderer;
import org.jfree.chart.renderer.category.CategoryItemRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * The colors of the series.
 *
 * <p>A color that is not valid is ignored, with a warning in the log.</p>
 */
public final class SeriesColors {

    private static final Logger LOGGER = LogManager.getLogger(SeriesColors.class);

    private SeriesColors() {
    }

    /**
     * Use the color of each line for the area around it.
     */
    public static void setDeviationColors(final JFreeChart chart) {
        final AbstractRenderer renderer = (AbstractRenderer) chart.getXYPlot().getRenderer();
        for (int i = 0; i < chart.getXYPlot().getSeriesCount(); i++) {
            renderer.setSeriesFillPaint(i, renderer.lookupSeriesPaint(i));
        }
    }

    static void setSeriesColors(final JFreeChart chart, final Configuration config) {
        final List<String> seriesColors = config.getSeriesColors();

        if (chart.getPlot() instanceof SpiderWebPlot) {
            setSeriesColors(chart.getPlot(), seriesColors);
        } else if (chart.getPlot() instanceof XYPlot) {
            final XYItemRenderer renderer = ((XYPlot) chart.getPlot()).getRenderer();
            setSeriesColors(renderer, seriesColors);
        } else {
            final CategoryItemRenderer renderer = ((CategoryPlot) chart.getPlot()).getRenderer();
            setSeriesColors(renderer, seriesColors);
        }
    }

    /**
     * Get the configured colors, without the invalid ones.
     */
    public static List<Color> getSeriesColors(final Configuration config) {
        final List<Color> colors = new ArrayList<>();
        for (final String colorName : config.getSeriesColors()) {
            try {
                final Color color = Colour.getColor(colorName);
                // "null" is no color
                if (color != null) {
                    colors.add(color);
                }
            } catch (final XPathException e) {
                LOGGER.warn("Invalid colour name or hex value specified for SeriesColors: " + colorName + ", it will be ignored.");
            }
        }
        return colors;
    }

    static void setSeriesColors(final Object renderer, final List<String> seriesColors) {
        for (int i = 0; i < seriesColors.size(); i++) {
            try {
                final Color color = Colour.getColor(seriesColors.get(i));

                if (renderer instanceof SpiderWebPlot) {
                    ((SpiderWebPlot) renderer).setSeriesPaint(i, color);
                } else if (renderer instanceof XYItemRenderer) {
                    ((XYItemRenderer) renderer).setSeriesPaint(i, color);
                } else if (renderer instanceof AbstractRenderer) {
                    ((AbstractRenderer) renderer).setSeriesPaint(i, color);
                } else {
                    ((CategoryItemRenderer) renderer).setSeriesPaint(i, color);
                }

            } catch (final XPathException e) {
                LOGGER.warn("Invalid colour name or hex value specified for SeriesColors: " + seriesColors.get(i) + ", default colour will be used instead.");
            }
        }
    }
}
