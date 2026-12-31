/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.style;

import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.SymbolAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.labels.CategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.MultiplePiePlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PolarPlot;
import org.jfree.chart.plot.SpiderWebPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.CategoryItemRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.xy.XYBarRenderer;
import org.jfree.chart.renderer.xy.XYDotRenderer;

import java.awt.Color;
import java.lang.reflect.Constructor;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;

/**
 * Applies the options for a plot and its axes.
 *
 * <p>{@link ChartStyle} has the options that are applied afterwards, when the chart is complete.</p>
 */
public final class PlotStyle {

    private PlotStyle() {
    }

    /**
     * Create an axis that looks the same as another one.
     */
    public static NumberAxis createNumberAxis(final ValueAxis axis) {
        final NumberAxis numberAxis = new NumberAxis();
        copyAxisStyle(axis, numberAxis);
        return numberAxis;
    }

    public static void copyAxisStyle(final ValueAxis axis, final ValueAxis numberAxis) {
        numberAxis.setLabel(axis.getLabel());
        numberAxis.setLabelFont(axis.getLabelFont());
        numberAxis.setLabelPaint(axis.getLabelPaint());
        numberAxis.setTickLabelFont(axis.getTickLabelFont());
        numberAxis.setTickLabelPaint(axis.getTickLabelPaint());
    }

    public static void setPolarParameters(final JFreeChart chart, final Configuration config) {
        final PolarPlot plot = (PolarPlot) chart.getPlot();
        if (config.getForegroundAlpha() != null) {
            plot.setForegroundAlpha(config.getForegroundAlpha());
        }
        plot.setAngleGridlinePaint(getGridlineColor(config));
        plot.setRadiusGridlinePaint(getGridlineColor(config));
        plot.setAngleGridlinesVisible(config.isDomainGridlinesVisible());
        plot.setRadiusGridlinesVisible(config.isRangeGridlinesVisible());
        plot.setRadiusMinorGridlinesVisible(false);
        plot.setOutlineVisible(config.isOutlineVisible());
        plot.setOutlinePaint(config.getOutlineColor()); //null

        if (config.getRangeUpperBound() != null) {
            plot.getAxis().setUpperBound(config.getRangeUpperBound());
        }
        if (config.getRangeLowerBound() != null) {
            plot.getAxis().setLowerBound(config.getRangeLowerBound());
        }
        SeriesColors.setSeriesColors(plot.getRenderer(), config.getSeriesColors());
    }

    public static void setCategoryChartParameters(final JFreeChart chart, final Configuration config) throws XPathException {
        setPlotAndNumberAxisParameters(chart, config);
        setCategoryRange(chart, config);
        setCategoryItemLabelGenerator(chart, config);
        setCategoryLabelPositions(chart, config);
        SeriesColors.setSeriesColors(chart, config);
        setAxisColors(chart, config);
    }

    public static void setPlotAndNumberAxisParameters(final JFreeChart chart, final Configuration config) {
        setRenderer(chart, config);
        if (chart.getPlot() instanceof CategoryPlot) {
            ChartStyle.setLogarithmicAxes(chart.getPlot(), config);
            final CategoryPlot categoryPlot = (CategoryPlot) chart.getPlot();
            if (config.getForegroundAlpha() != null) {
                categoryPlot.setForegroundAlpha(config.getForegroundAlpha());
            }
            categoryPlot.setDomainGridlinePaint(getGridlineColor(config));
            categoryPlot.setRangeGridlinePaint(getGridlineColor(config));
            categoryPlot.setDomainGridlinesVisible(config.isDomainGridlinesVisible());
            categoryPlot.setRangeGridlinesVisible(config.isRangeGridlinesVisible());
            categoryPlot.setRangeZeroBaselineVisible(config.isRangeZeroBaselineVisible());

            categoryPlot.setOutlineVisible(config.isOutlineVisible());
            categoryPlot.setOutlinePaint(config.getOutlineColor()); //null

            if (config.getDomainLowerMargin() != null) {
                categoryPlot.getDomainAxis().setLowerMargin(config.getDomainLowerMargin());
            }
            if (config.getDomainUpperMargin() != null) {
                categoryPlot.getDomainAxis().setUpperMargin(config.getDomainUpperMargin());
            }

            // the GanttChart has a time axis
            if (categoryPlot.getRangeAxis() instanceof NumberAxis) {
                final NumberAxis rangeAxis = (NumberAxis) categoryPlot.getRangeAxis();
                if (config.getRangeLowerMargin() != null) {
                    rangeAxis.setLowerMargin(config.getRangeLowerMargin());
                }
                if (config.getRangeUpperMargin() != null) {
                    rangeAxis.setUpperMargin(config.getRangeUpperMargin());
                }
                rangeAxis.setAutoRangeIncludesZero(config.isRangeAutoRangeIncludesZero());
                if (config.isRangeIntegerTickUnits()) {
                    rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
                }
            }

        } else if (chart.getPlot() instanceof XYPlot) {
            final XYPlot xyPlot = (XYPlot) chart.getPlot();
            if (config.getForegroundAlpha() != null) {
                xyPlot.setForegroundAlpha(config.getForegroundAlpha());
            }

            xyPlot.setDomainGridlinePaint(getGridlineColor(config));
            xyPlot.setRangeGridlinePaint(getGridlineColor(config));
            xyPlot.setDomainGridlinesVisible(config.isDomainGridlinesVisible());
            xyPlot.setRangeGridlinesVisible(config.isRangeGridlinesVisible());
            xyPlot.setDomainZeroBaselineVisible(config.isDomainZeroBaselineVisible());
            xyPlot.setRangeZeroBaselineVisible(config.isRangeZeroBaselineVisible());

            xyPlot.setOutlineVisible(config.isOutlineVisible());
            xyPlot.setOutlinePaint(config.getOutlineColor()); //null

            if (config.isUseDomainSymbolAxis()) {
                final int seriesCount = xyPlot.getDataset().getSeriesCount();
                final String[] seriesKeys = new String[seriesCount];
                for (int i = 0; i < seriesCount; i++) {
                    seriesKeys[i] = (String) xyPlot.getDataset().getSeriesKey(i);
                }
                final SymbolAxis xAxis = new SymbolAxis(config.getDomainAxisLabel(), seriesKeys);
                xAxis.setGridBandsVisible(config.isDomainGridbandsVisible());
                xyPlot.setDomainAxis(xAxis);
            }

            if (config.isUseRangeSymbolAxis()) {
                final int seriesCount = xyPlot.getDataset().getSeriesCount();
                final String[] seriesKeys = new String[seriesCount];
                for (int i = 0; i < seriesCount; i++) {
                    seriesKeys[i] = (String) xyPlot.getDataset().getSeriesKey(i);
                }
                final SymbolAxis yAxis = new SymbolAxis(config.getRangeAxisLabel(), seriesKeys);
                yAxis.setGridBandsVisible(config.isRangeGridbandsVisible());
                xyPlot.setRangeAxis(yAxis);
            }

            if (config.isUseDomainNumberAxis()) {
                final NumberAxis xAxis = new NumberAxis(config.getDomainAxisLabel());
                xyPlot.setDomainAxis(xAxis);
            }

            // after the options above, because these also replace the axes
            ChartStyle.setLogarithmicAxes(xyPlot, config);

            if (xyPlot.getDomainAxis() instanceof NumberAxis) {
                final NumberAxis domainAxis = (NumberAxis) xyPlot.getDomainAxis();
                final Double domainLowerBound = config.getDomainLowerBound();
                final Double domainUpperBound = config.getDomainUpperBound();
                final Double domainLowerMargin = config.getDomainLowerMargin();
                final Double domainUpperMargin = config.getDomainUpperMargin();

                if (domainUpperBound != null) {
                    domainAxis.setUpperBound(domainUpperBound);
                }
                if (domainLowerBound != null) {
                    domainAxis.setLowerBound(domainLowerBound);
                }

                if (domainLowerMargin != null) {
                    domainAxis.setLowerMargin(domainLowerMargin);
                }
                if (domainUpperMargin != null) {
                    domainAxis.setUpperMargin(domainUpperMargin);
                }

                if (config.isDomainIntegerTickUnits()) {
                    domainAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
                }
                domainAxis.setAutoRangeIncludesZero(config.isDomainAutoRangeIncludesZero());
            }

            if (xyPlot.getRangeAxis() instanceof NumberAxis) {
                final NumberAxis rangeAxis = (NumberAxis) xyPlot.getRangeAxis();
                final Double rangeLowerBound = config.getRangeLowerBound();
                final Double rangeUpperBound = config.getRangeUpperBound();
                final Double rangeLowerMargin = config.getRangeLowerMargin();
                final Double rangeUpperMargin = config.getRangeUpperMargin();

                if (rangeUpperBound != null) {
                    xyPlot.getRangeAxis().setUpperBound(rangeUpperBound);
                }
                if (rangeLowerBound != null) {
                    xyPlot.getRangeAxis().setLowerBound(rangeLowerBound);
                }

                if (rangeLowerMargin != null) {
                    rangeAxis.setLowerMargin(rangeLowerMargin);
                }
                if (rangeUpperMargin != null) {
                    rangeAxis.setUpperMargin(rangeUpperMargin);
                }

                if (config.isRangeIntegerTickUnits()) {
                    rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
                }
                rangeAxis.setAutoRangeIncludesZero(config.isRangeAutoRangeIncludesZero());
            }
            SeriesColors.setSeriesColors(chart, config);
        } else if (chart.getPlot() instanceof PiePlot || chart.getPlot() instanceof MultiplePiePlot) {
            final PiePlot piePlot;
            if (chart.getPlot() instanceof MultiplePiePlot) {
                piePlot = (PiePlot) ((MultiplePiePlot) chart.getPlot()).getPieChart().getPlot();
            } else {
                piePlot = (PiePlot) chart.getPlot();
            }

            if (config.getForegroundAlpha() != null) {
                piePlot.setForegroundAlpha(config.getForegroundAlpha());
            }

            piePlot.setSectionOutlinesVisible(config.isPieSectionOutlinesVisible());
            piePlot.setOutlineVisible(config.isOutlineVisible());
            piePlot.setOutlinePaint(config.getOutlineColor()); //null
            piePlot.setShadowPaint(config.getPieShadowColor()); //null
        }
    }

    /**
     * The gridlines of JFreeChart are white, which is not visible on the default white background.
     */
    public static Color getGridlineColor(final Configuration config) {
        if (config.getGridlineColor() != null) {
            return config.getGridlineColor();
        }
        final Color background = config.getPlotBackgroundColor();
        return background == null || Color.WHITE.equals(background) ? Color.LIGHT_GRAY : Color.WHITE;
    }

    public static void setTimeSeriesParameters(final JFreeChart chart, final Configuration config) {
        final XYPlot plot = chart.getXYPlot();

        final DateAxis timeAxis = (DateAxis) plot.getDomainAxis();
        setTimeAxisParameters(timeAxis, config);
        if (config.getDomainLowerMargin() != null) {
            timeAxis.setLowerMargin(config.getDomainLowerMargin());
        }
        if (config.getDomainUpperMargin() != null) {
            timeAxis.setUpperMargin(config.getDomainUpperMargin());
        }
        if (config.getValueAxisColor() != null) {
            plot.getRangeAxis().setLabelPaint(config.getValueAxisColor());
        }

        setPlotAndNumberAxisParameters(chart, config);
    }

    public static void setTimeAxisParameters(final DateAxis timeAxis, final Configuration config) {
        timeAxis.setTimeZone(config.getTimeZone());
        if (config.getDateFormat() != null) {
            final DateFormat dateFormat = new SimpleDateFormat(config.getDateFormat());
            dateFormat.setTimeZone(config.getTimeZone());
            timeAxis.setDateFormatOverride(dateFormat);
        }
        if (config.getTimeAxisColor() != null) {
            timeAxis.setLabelPaint(config.getTimeAxisColor());
        }
    }

    private static void setRenderer(final JFreeChart chart, final Configuration config) {
        if (chart.getPlot() instanceof CategoryPlot && config.isOnlyShape()) {
            final CategoryPlot plot = (CategoryPlot) chart.getPlot();
            final CategoryItemRenderer renderer = new LineAndShapeRenderer(false, true);
            plot.setDomainGridlinesVisible(true);
            plot.setRangeGridlinesVisible(true);
            plot.setRenderer(renderer);
        } else if (chart.getPlot() instanceof XYPlot) {
            final XYPlot xyPlot = (XYPlot) chart.getPlot();
            if (config.getDotWidth() != 1 || config.getDotHeight() != 1) {
                final XYDotRenderer xyDotRenderer = new XYDotRenderer();
                if (config.getDotWidth() != 1) {
                    xyDotRenderer.setDotWidth(config.getDotWidth());
                }
                if (config.getDotHeight() != 1) {
                    xyDotRenderer.setDotHeight(config.getDotHeight());
                }
                xyPlot.setRenderer(xyDotRenderer);
            } else if (xyPlot.getRenderer() instanceof XYBarRenderer) {
                final XYBarRenderer xyPlotRenderer = (XYBarRenderer) xyPlot.getRenderer();
                if (config.isUseYInterval()) {
                    xyPlotRenderer.setUseYInterval(true);
                    xyPlot.setRenderer(xyPlotRenderer);
                }

            }
        }
    }

    private static void setCategoryRange(final JFreeChart chart, final Configuration config) {
        final Double rangeLowerBound = config.getRangeLowerBound();
        final Double rangeUpperBound = config.getRangeUpperBound();

        if (rangeUpperBound != null) {
            if (chart.getPlot() instanceof SpiderWebPlot) {
                ((SpiderWebPlot) chart.getPlot()).setMaxValue(rangeUpperBound);
                return;
            } else {
                ((CategoryPlot) chart.getPlot()).getRangeAxis().setUpperBound(rangeUpperBound);
            }
        }

        // the axes of a SpiderWebPlot always start at zero
        if (rangeLowerBound != null && chart.getPlot() instanceof CategoryPlot) {
            ((CategoryPlot) chart.getPlot()).getRangeAxis().setLowerBound(rangeLowerBound);
        }
    }

    private static void setCategoryItemLabelGenerator(final JFreeChart chart, final Configuration config) throws XPathException {
        final String className = config.getCategoryItemLabelGeneratorClass();
        final CategoryItemLabelGenerator generator;

        if (className != null) {
            try {
                // do not run any code of a class before it is known to be a generator
                final Class<?> generatorClass = Class.forName(className, false, PlotStyle.class.getClassLoader());
                if (!CategoryItemLabelGenerator.class.isAssignableFrom(generatorClass)) {
                    throw new IllegalArgumentException("the class is not a CategoryItemLabelGenerator");
                }

                final Class[] argsClass = new Class[]{String.class, NumberFormat.class};
                final String param = config.getCategoryItemLabelGeneratorParameter();
                final NumberFormat fmt = new DecimalFormat(config.getCategoryItemLabelGeneratorNumberFormat());
                final Object[] args = new Object[]{param, fmt};

                final Constructor<?> argsConstructor = generatorClass.getConstructor(argsClass);

                generator = (CategoryItemLabelGenerator) argsConstructor.newInstance(args);

            } catch (final ReflectiveOperationException | RuntimeException e) {
                throw (new XPathException(String.format("Cannot instantiate CategoryItemLabelGeneratorClass: %s, exception: %s", className, e)));
            }

            if (chart.getPlot() instanceof SpiderWebPlot) {
                ((SpiderWebPlot) chart.getPlot()).setLabelGenerator(generator);
            } else {
                final CategoryItemRenderer renderer = ((CategoryPlot) chart.getPlot()).getRenderer();

                renderer.setDefaultItemLabelGenerator(generator);

                // This method should no longer be used (as of version 1.0.6).
                // It is sufficient to rely on {@link #setSeriesItemLabelsVisible(int,
                // Boolean)} and {@link #setBaseItemLabelsVisible(boolean)}.
                //renderer.setItemLabelsVisible(true);
                renderer.setDefaultItemLabelsVisible(true);
            }
        }
    }

    private static void setCategoryLabelPositions(final JFreeChart chart, final Configuration config) {
        final CategoryLabelPositions positions = config.getCategoryLabelPositions();
        if (chart.getPlot() instanceof CategoryPlot) {
            ((CategoryPlot) chart.getPlot()).getDomainAxis().setCategoryLabelPositions(positions);
        }
    }

    private static void setAxisColors(final JFreeChart chart, final Configuration config) {
        final Color categoryAxisColor = config.getCategoryAxisColor();
        final Color valueAxisColor = config.getValueAxisColor();

        if (categoryAxisColor != null) {
            if (chart.getPlot() instanceof SpiderWebPlot) {
                ((SpiderWebPlot) chart.getPlot()).setAxisLinePaint(categoryAxisColor);
            } else {
                ((CategoryPlot) chart.getPlot()).getDomainAxis().setLabelPaint(categoryAxisColor);
            }
        }

        // a SpiderWebPlot has no value axis
        if (valueAxisColor != null && chart.getPlot() instanceof CategoryPlot) {
            ((CategoryPlot) chart.getPlot()).getRangeAxis().setLabelPaint(valueAxisColor);
        }
    }

    public static void setCommonParameters(final JFreeChart chart, final Configuration config) {
        setColors(chart, config);
    }

    private static void setColors(final JFreeChart chart, final Configuration config) {
        final Color titleColor = config.getTitleColor();
        final Color chartBackgroundColor = config.getChartBackgroundColor();
        final Color plotBackgroundColor = config.getPlotBackgroundColor();

        // there is no title when it is not configured
        if (titleColor != null && chart.getTitle() != null) {
            chart.getTitle().setPaint(titleColor);
        }

        if (chartBackgroundColor != null) {
            chart.setBackgroundPaint(chartBackgroundColor);
        }

        chart.getPlot().setBackgroundPaint(plotBackgroundColor); //null
        if (chart.getPlot() instanceof MultiplePiePlot) {
            ((MultiplePiePlot) chart.getPlot()).getPieChart().getPlot().setBackgroundPaint(plotBackgroundColor); //null
        }
    }
}
