/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.style;

import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.data.DatasetBuilder;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.Axis;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.LogarithmicAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.axis.SubCategoryAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.labels.StandardXYItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.CombinedDomainCategoryPlot;
import org.jfree.chart.plot.CombinedDomainXYPlot;
import org.jfree.chart.plot.CombinedRangeCategoryPlot;
import org.jfree.chart.plot.CombinedRangeXYPlot;
import org.jfree.chart.plot.FastScatterPlot;
import org.jfree.chart.plot.IntervalMarker;
import org.jfree.chart.plot.Marker;
import org.jfree.chart.plot.MultiplePiePlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.PolarPlot;
import org.jfree.chart.plot.RingPlot;
import org.jfree.chart.plot.SpiderWebPlot;
import org.jfree.chart.plot.ValueAxisPlot;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.AbstractRenderer;
import org.jfree.chart.renderer.DefaultPolarItemRenderer;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.BoxAndWhiskerRenderer;
import org.jfree.chart.renderer.category.CategoryItemRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.StackedAreaRenderer;
import org.jfree.chart.renderer.category.StackedBarRenderer;
import org.jfree.chart.renderer.xy.StackedXYBarRenderer;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.chart.renderer.xy.XYBarRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.title.LegendTitle;
import org.jfree.chart.title.PaintScaleLegend;
import org.jfree.chart.title.TextTitle;
import org.jfree.chart.title.Title;
import org.jfree.chart.ui.Layer;
import org.jfree.chart.ui.RectangleAnchor;
import org.jfree.chart.ui.RectangleEdge;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.chart.ui.TextAnchor;
import org.jfree.data.Range;
import org.jspecify.annotations.Nullable;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Stroke;
import java.awt.geom.Rectangle2D;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Applies the options that are the same for many chart types: texts, axes, markers, lines, bars and pies.
 *
 * <p>An option that is not configured does not change the chart, and an option is ignored when a chart does not have the
 * part that it is for.</p>
 */
public final class ChartStyle {

    private static final Color MARKER_COLOR = new Color(200, 0, 0);
    private static final int INTERVAL_ALPHA = 51;
    // in pixels, Java 8 needs 0.1 second for one dashed line of this length
    private static final double MAX_DISTANCE = 10_000_000;
    private static final double MAX_TIME_RANGE = 10_000d * 366 * 24 * 60 * 60 * 1000;

    private ChartStyle() {
    }

    // ---- the chart: titles, legend and all texts

    public static void applyToChart(final JFreeChart chart, final Configuration config) {
        if (config.getSubtitle() != null) {
            final TextTitle subtitle = new TextTitle(config.getSubtitle());
            if (chart.getTitle() != null) {
                subtitle.setFont(chart.getTitle().getFont().deriveFont(Font.PLAIN, 12f));
            }
            chart.addSubtitle(0, subtitle);
        }
        if (chart.getTitle() != null) {
            chart.getTitle().setFont(getFont(chart.getTitle().getFont(), config, config.getTitleFontSize()));
            if (config.getTextColor() != null && config.getTitleColor() == null) {
                chart.getTitle().setPaint(config.getTextColor());
            }
        }
        for (final Title title : chart.getSubtitles()) {
            applyToSubtitle(title, config);
        }

        if (config.getPadding() != null) {
            final int padding = config.getPadding();
            chart.setPadding(new RectangleInsets(padding, padding, padding, padding));
        }
        if (config.getBorderVisible() != null) {
            chart.setBorderVisible(config.getBorderVisible());
        }
        if (config.getBorderColor() != null) {
            chart.setBorderPaint(config.getBorderColor());
        }

        applyTexts(chart.getPlot(), config);
        // the last step, because JFreeChart calculates the ranges again after other changes
        includeMarkers(chart.getPlot(), null, null);
        verifyAxes(chart.getPlot(), Math.max(config.getImageWidth(), config.getImageHeight()));
    }

    private static void applyToSubtitle(final Title title, final Configuration config) {
        final Color color = config.getTextColor();
        if (title instanceof TextTitle) {
            final TextTitle subtitle = (TextTitle) title;
            subtitle.setFont(getFont(subtitle.getFont(), config, null));
            if (color != null) {
                subtitle.setPaint(color);
            }
            return;
        }

        if (title instanceof LegendTitle) {
            final LegendTitle legend = (LegendTitle) title;
            legend.setItemFont(getFont(legend.getItemFont(), config, config.getLegendFontSize()));
            if (color != null) {
                legend.setItemPaint(color);
                // a white box is only useful for black text
                legend.setBackgroundPaint(null);
            }
        } else if (title instanceof PaintScaleLegend) {
            final PaintScaleLegend legend = (PaintScaleLegend) title;
            applyTexts(legend.getAxis(), config);
            if (color != null) {
                legend.setBackgroundPaint(null);
            }
        }
        if (config.getLegendPosition() != null) {
            title.setPosition(config.getLegendPosition());
        }
    }

    private static void applyTexts(final Plot plot, final Configuration config) {
        final Color color = config.getTextColor();
        for (final Plot subplot : getSubplots(plot)) {
            applyTexts(subplot, config);
        }
        for (final Axis axis : getAxes(plot)) {
            applyTexts(axis, config);
        }

        if (plot instanceof CategoryPlot) {
            final CategoryPlot categoryPlot = (CategoryPlot) plot;
            for (int i = 0; i < categoryPlot.getRendererCount(); i++) {
                applyItemLabelTexts(categoryPlot.getRenderer(i), config);
            }
        } else if (plot instanceof XYPlot) {
            final XYPlot xyPlot = (XYPlot) plot;
            for (int i = 0; i < xyPlot.getRendererCount(); i++) {
                applyItemLabelTexts(xyPlot.getRenderer(i), config);
            }
        } else if (plot instanceof PolarPlot) {
            final PolarPlot polarPlot = (PolarPlot) plot;
            polarPlot.setAngleLabelFont(getFont(polarPlot.getAngleLabelFont(), config, config.getTickLabelFontSize()));
            if (color != null) {
                polarPlot.setAngleLabelPaint(color);
            }
        } else if (plot instanceof SpiderWebPlot) {
            final SpiderWebPlot spiderWebPlot = (SpiderWebPlot) plot;
            spiderWebPlot.setLabelFont(getFont(spiderWebPlot.getLabelFont(), config, config.getLabelFontSize()));
            if (color != null) {
                spiderWebPlot.setLabelPaint(color);
            }
        } else if (plot instanceof PiePlot<?>) {
            final PiePlot<?> piePlot = (PiePlot<?>) plot;
            // these labels have their own background, so these keep their color
            piePlot.setLabelFont(getFont(piePlot.getLabelFont(), config, config.getLabelFontSize()));
        } else if (plot instanceof MultiplePiePlot) {
            final MultiplePiePlot multiplePiePlot = (MultiplePiePlot) plot;
            final JFreeChart pie = multiplePiePlot.getPieChart();
            applyTexts(pie.getPlot(), config);
            pie.getTitle().setFont(getFont(pie.getTitle().getFont(), config, null));
            if (color != null) {
                pie.getTitle().setPaint(color);
            }
        }
    }

    private static void applyTexts(final Axis axis, final Configuration config) {
        axis.setLabelFont(getFont(axis.getLabelFont(), config, config.getLabelFontSize()));
        axis.setTickLabelFont(getFont(axis.getTickLabelFont(), config, config.getTickLabelFontSize()));
        if (axis instanceof SubCategoryAxis) {
            final SubCategoryAxis subCategoryAxis = (SubCategoryAxis) axis;
            subCategoryAxis.setSubLabelFont(getFont(subCategoryAxis.getSubLabelFont(), config, config.getTickLabelFontSize()));
        }

        final Color color = config.getTextColor();
        if (color != null) {
            axis.setTickLabelPaint(color);
            if (axis instanceof SubCategoryAxis) {
                final SubCategoryAxis subCategoryAxis = (SubCategoryAxis) axis;
                subCategoryAxis.setSubLabelPaint(color);
            }
            // the color of an axis has been set before
            if (!hasColor(axis, config)) {
                axis.setLabelPaint(color);
            }
        }
    }

    private static boolean hasColor(final Axis axis, final Configuration config) {
        final Object paint = axis.getLabelPaint();
        for (final Configuration.Chart chart : config.getCharts()) {
            if (hasColor(axis, chart.configuration())) {
                return true;
            }
        }
        return paint.equals(config.getDomainAxisColor()) || paint.equals(config.getRangeAxisColor())
                || paint.equals(config.getCategoryAxisColor()) || paint.equals(config.getValueAxisColor())
                || paint.equals(config.getTimeAxisColor());
    }

    private static void applyItemLabelTexts(final Object renderer, final Configuration config) {
        if (renderer instanceof AbstractRenderer) {
            final AbstractRenderer labels = (AbstractRenderer) renderer;
            labels.setDefaultItemLabelFont(getFont(labels.getDefaultItemLabelFont(), config, config.getItemLabelFontSize()));
            if (config.getTextColor() != null) {
                labels.setDefaultItemLabelPaint(config.getTextColor());
            }
        }
    }

    private static Font getFont(final Font font, final Configuration config, final @Nullable Float size) {
        final Font family = config.getFontFamily() == null ? font : new Font(config.getFontFamily(), font.getStyle(), font.getSize());
        return size == null ? family : family.deriveFont(size);
    }

    // ---- the plot

    public static void applyToPlot(final Plot plot, final Configuration config) {
        applyToAxes(plot, config);

        if (plot instanceof CategoryPlot) {
            final CategoryPlot categoryPlot = (CategoryPlot) plot;
            final CategoryItemRenderer renderer = categoryPlot.getRenderer();
            applyToBars(renderer, config);
            applyToLines(renderer, categoryPlot.getDataset() == null ? 0 : categoryPlot.getDataset().getRowCount(), config);
            if (config.getItemLabelsVisible() != null) {
                if (config.getItemLabelsVisible() && config.getCategoryItemLabelGeneratorClass() == null) {
                    renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator(
                            config.getItemLabelFormat(), new DecimalFormat(config.getItemLabelNumberFormat())));
                }
                renderer.setDefaultItemLabelsVisible(config.getItemLabelsVisible());
            }
            if (config.getCategoryMargin() != null) {
                categoryPlot.getDomainAxis().setCategoryMargin(config.getCategoryMargin());
            }
            if (Boolean.TRUE.equals(config.getStackedAsPercentages())) {
                applyPercentages(renderer, categoryPlot.getRangeAxis(), config);
            }
            if (!config.getDomainMarkers().isEmpty()) {
                throw new IllegalArgumentException("The domainMarkers need a chart with numbers or dates on the domain axis.");
            }
            for (final Configuration.Marker marker : config.getRangeMarkers()) {
                final Marker rangeMarker = createMarker(marker, categoryPlot.getRangeAxis(), config,
                        categoryPlot.getOrientation() == PlotOrientation.VERTICAL);
                categoryPlot.addRangeMarker(rangeMarker, getLayer(rangeMarker));
            }

        } else if (plot instanceof XYPlot) {
            final XYPlot xyPlot = (XYPlot) plot;
            final XYItemRenderer renderer = xyPlot.getRenderer();
            applyToBars(renderer, config);
            applyToLines(renderer, xyPlot.getSeriesCount(), config);
            if (config.getItemLabelsVisible() != null) {
                if (config.getItemLabelsVisible()) {
                    renderer.setDefaultItemLabelGenerator(createLabelGenerator(xyPlot.getDomainAxis(), config));
                }
                renderer.setDefaultItemLabelsVisible(config.getItemLabelsVisible());
            }
            if (Boolean.TRUE.equals(config.getStackedAsPercentages())) {
                applyPercentages(renderer, xyPlot.getRangeAxis(), config);
            }
            final boolean vertical = xyPlot.getOrientation() == PlotOrientation.VERTICAL;
            for (final Configuration.Marker marker : config.getDomainMarkers()) {
                final Marker domainMarker = createMarker(marker, xyPlot.getDomainAxis(), config, !vertical);
                xyPlot.addDomainMarker(domainMarker, getLayer(domainMarker));
            }
            for (final Configuration.Marker marker : config.getRangeMarkers()) {
                final Marker rangeMarker = createMarker(marker, xyPlot.getRangeAxis(), config, vertical);
                xyPlot.addRangeMarker(rangeMarker, getLayer(rangeMarker));
            }

        } else if (plot instanceof PolarPlot) {
            final PolarPlot polarPlot = (PolarPlot) plot;
            applyToLines(polarPlot.getRenderer(), polarPlot.getDataset() == null ? 0 : polarPlot.getDataset().getSeriesCount(), config);
        } else if (plot instanceof SpiderWebPlot) {
            final SpiderWebPlot spiderWebPlot = (SpiderWebPlot) plot;
            final int count = spiderWebPlot.getDataset() == null ? 0 : spiderWebPlot.getDataset().getRowCount();
            for (int i = 0; i < count && hasStrokes(config); i++) {
                spiderWebPlot.setSeriesOutlineStroke(i, createStroke(i, config));
            }
        } else if (plot instanceof PiePlot<?>) {
            final PiePlot<?> piePlot = (PiePlot<?>) plot;
            applyToPie(piePlot, config);
        } else if (plot instanceof MultiplePiePlot) {
            final MultiplePiePlot multiplePiePlot = (MultiplePiePlot) plot;
            applyToPie((PiePlot<?>) multiplePiePlot.getPieChart().getPlot(), config);
        }
    }

    /**
     * Replace the axes with numbers. This must be done before the other settings of the axes.
     */
    static void setLogarithmicAxes(final Plot plot, final Configuration config) {
        if (plot instanceof XYPlot && Boolean.TRUE.equals(config.getDomainLogarithmic())) {
            final XYPlot xyPlot = (XYPlot) plot;
            xyPlot.setDomainAxis(createLogarithmicAxis(xyPlot.getDomainAxis()));
        }
        if (Boolean.TRUE.equals(config.getRangeLogarithmic())) {
            if (plot instanceof XYPlot) {
                final XYPlot xyPlot = (XYPlot) plot;
                xyPlot.setRangeAxis(createLogarithmicAxis(xyPlot.getRangeAxis()));
            } else if (plot instanceof CategoryPlot) {
                final CategoryPlot categoryPlot = (CategoryPlot) plot;
                categoryPlot.setRangeAxis(createLogarithmicAxis(categoryPlot.getRangeAxis()));
            }
        }
    }

    private static ValueAxis createLogarithmicAxis(final ValueAxis axis) {
        if (axis.getClass() != NumberAxis.class) {
            throw new IllegalArgumentException("Only an axis with numbers can be logarithmic.");
        }
        final LogarithmicAxis logarithmicAxis = new LogarithmicAxis(axis.getLabel());
        PlotStyle.copyAxisStyle(axis, logarithmicAxis);
        // values below 10 are allowed, bars start at zero
        logarithmicAxis.setStrictValuesFlag(false);
        return logarithmicAxis;
    }

    private static void applyToAxes(final Plot plot, final Configuration config) {
        final Axis domainAxis = getDomainAxis(plot);
        final ValueAxis rangeAxis = getRangeAxis(plot);

        applyToAxis(domainAxis, config.getDomainAxisColor(), config.getDomainAxisVisible(), config.getDomainInverted(),
                config.getDomainTickUnit(), config.getDomainNumberFormat());
        applyToAxis(rangeAxis, config.getRangeAxisColor(), config.getRangeAxisVisible(), config.getRangeInverted(),
                config.getRangeTickUnit(), config.getRangeNumberFormat());

        if (config.getDomainVerticalTickLabels() != null && domainAxis instanceof ValueAxis) {
            final ValueAxis valueAxis = (ValueAxis) domainAxis;
            valueAxis.setVerticalTickLabels(config.getDomainVerticalTickLabels());
        }
        for (final Axis axis : getAxes(plot)) {
            if (axis instanceof DateAxis) {
                final DateAxis dateAxis = (DateAxis) axis;
                if (config.getTimeUpperBound() != null) {
                    dateAxis.setUpperBound(parseDate(config.getTimeUpperBound(), config));
                }
                if (config.getTimeLowerBound() != null) {
                    dateAxis.setLowerBound(parseDate(config.getTimeLowerBound(), config));
                }
            }
        }
    }

    private static void applyToAxis(final @Nullable Axis axis, final @Nullable Color color, final @Nullable Boolean visible, final @Nullable Boolean inverted,
                                    final @Nullable Double tickUnit, final @Nullable String numberFormat) {
        if (axis == null) {
            return;
        }
        if (color != null) {
            axis.setLabelPaint(color);
        }
        if (visible != null) {
            axis.setVisible(visible);
        }
        if (inverted != null && axis instanceof ValueAxis) {
            final ValueAxis valueAxis = (ValueAxis) axis;
            valueAxis.setInverted(inverted);
        }
        if (axis instanceof NumberAxis) {
            final NumberAxis numberAxis = (NumberAxis) axis;
            final NumberFormat format = numberFormat == null ? null : new DecimalFormat(numberFormat);
            if (format != null) {
                numberAxis.setNumberFormatOverride(format);
            }
            if (tickUnit != null) {
                numberAxis.setTickUnit(new NumberTickUnit(tickUnit, format == null ? NumberFormat.getNumberInstance() : format));
            }
        }
    }

    private static void applyToBars(final Object renderer, final Configuration config) {
        if (renderer instanceof BarRenderer) {
            final BarRenderer bars = (BarRenderer) renderer;
            if (config.getBarMargin() != null) {
                bars.setItemMargin(config.getBarMargin());
            }
            if (config.getMaximumBarWidth() != null) {
                bars.setMaximumBarWidth(config.getMaximumBarWidth());
            }
            if (config.getBarOutlinesVisible() != null) {
                bars.setDrawBarOutline(config.getBarOutlinesVisible());
            }
        } else if (renderer instanceof BoxAndWhiskerRenderer) {
            final BoxAndWhiskerRenderer boxes = (BoxAndWhiskerRenderer) renderer;
            if (config.getBarMargin() != null) {
                boxes.setItemMargin(config.getBarMargin());
            }
            if (config.getMaximumBarWidth() != null) {
                boxes.setMaximumBarWidth(config.getMaximumBarWidth());
            }
        } else if (renderer instanceof XYBarRenderer) {
            final XYBarRenderer bars = (XYBarRenderer) renderer;
            if (config.getBarMargin() != null) {
                bars.setMargin(config.getBarMargin());
            }
            if (config.getBarOutlinesVisible() != null) {
                bars.setDrawBarOutline(config.getBarOutlinesVisible());
            }
        }
    }

    private static void applyToLines(final Object renderer, final int seriesCount, final Configuration config) {
        if (hasStrokes(config) && renderer instanceof AbstractRenderer) {
            final AbstractRenderer lines = (AbstractRenderer) renderer;
            for (int i = 0; i < seriesCount; i++) {
                lines.setSeriesStroke(i, createStroke(i, config));
            }
        }

        final Boolean linesVisible = config.getLinesVisible();
        final Boolean shapesVisible = config.getShapesVisible();
        if (linesVisible != null) {
            if (renderer instanceof LineAndShapeRenderer) {
                final LineAndShapeRenderer lines = (LineAndShapeRenderer) renderer;
                lines.setDefaultLinesVisible(linesVisible);
            } else if (renderer instanceof XYLineAndShapeRenderer) {
                final XYLineAndShapeRenderer lines = (XYLineAndShapeRenderer) renderer;
                lines.setDefaultLinesVisible(linesVisible);
            } else if (renderer instanceof StandardXYItemRenderer) {
                final StandardXYItemRenderer lines = (StandardXYItemRenderer) renderer;
                lines.setPlotLines(linesVisible);
            }
        }
        if (shapesVisible != null) {
            if (renderer instanceof LineAndShapeRenderer) {
                final LineAndShapeRenderer shapes = (LineAndShapeRenderer) renderer;
                shapes.setDefaultShapesVisible(shapesVisible);
            } else if (renderer instanceof XYLineAndShapeRenderer) {
                final XYLineAndShapeRenderer shapes = (XYLineAndShapeRenderer) renderer;
                shapes.setDefaultShapesVisible(shapesVisible);
            } else if (renderer instanceof StandardXYItemRenderer) {
                final StandardXYItemRenderer shapes = (StandardXYItemRenderer) renderer;
                shapes.setBaseShapesVisible(shapesVisible);
            } else if (renderer instanceof DefaultPolarItemRenderer) {
                final DefaultPolarItemRenderer shapes = (DefaultPolarItemRenderer) renderer;
                shapes.setShapesVisible(shapesVisible);
            }
        }
    }

    private static boolean hasStrokes(final Configuration config) {
        return config.getLineWidth() != null || !config.getLineStyles().isEmpty();
    }

    private static Stroke createStroke(final int series, final Configuration config) {
        final float width = config.getLineWidth() == null ? 1 : config.getLineWidth();
        final List<Configuration.LineStyle> styles = config.getLineStyles();
        return (series < styles.size() ? styles.get(series) : Configuration.LineStyle.SOLID).createStroke(width);
    }

    private static StandardXYItemLabelGenerator createLabelGenerator(final ValueAxis domainAxis, final Configuration config) {
        final NumberFormat numberFormat = new DecimalFormat(config.getItemLabelNumberFormat());
        if (domainAxis instanceof DateAxis) {
            final DateFormat dateFormat = config.getDateFormat() == null
                    ? DateFormat.getInstance() : new SimpleDateFormat(config.getDateFormat());
            dateFormat.setTimeZone(config.getTimeZone());
            return new StandardXYItemLabelGenerator(config.getItemLabelFormat(), dateFormat, numberFormat);
        }
        return new StandardXYItemLabelGenerator(config.getItemLabelFormat(), numberFormat, numberFormat);
    }

    private static void applyPercentages(final Object renderer, final ValueAxis axis, final Configuration config) {
        if (renderer instanceof StackedBarRenderer) {
            final StackedBarRenderer bars = (StackedBarRenderer) renderer;
            bars.setRenderAsPercentages(true);
        } else if (renderer instanceof StackedAreaRenderer) {
            final StackedAreaRenderer areas = (StackedAreaRenderer) renderer;
            areas.setRenderAsPercentages(true);
        } else if (renderer instanceof StackedXYBarRenderer) {
            final StackedXYBarRenderer bars = (StackedXYBarRenderer) renderer;
            bars.setRenderAsPercentages(true);
        } else {
            throw new IllegalArgumentException("The option stackedAsPercentages is not supported by this chart type.");
        }
        if (axis instanceof NumberAxis && config.getRangeNumberFormat() == null) {
            final NumberAxis numberAxis = (NumberAxis) axis;
            numberAxis.setNumberFormatOverride(new DecimalFormat("0%"));
        }
        if (config.getRangeUpperMargin() == null) {
            axis.setUpperMargin(0);
        }
        axis.configure();
    }

    private static <K extends Comparable<K>> void applyToPie(final PiePlot<K> plot, final Configuration config) {
        if (config.getPieStartAngle() != null) {
            plot.setStartAngle(config.getPieStartAngle());
        }
        if (Boolean.FALSE.equals(config.getPieLabelsVisible())) {
            plot.setLabelGenerator(null);
        }
        if (config.getRingSectionDepth() != null && plot instanceof RingPlot) {
            final RingPlot ringPlot = (RingPlot) plot;
            ringPlot.setSectionDepth(config.getRingSectionDepth());
        }
        if (plot.getDataset() != null) {
            for (final K key : plot.getDataset().getKeys()) {
                final Double percent = config.getPieExplodedSections().get(key.toString());
                if (percent != null) {
                    plot.setExplodePercent(key, percent);
                }
            }
        }
    }

    // ---- markers

    /**
     * Create a marker.
     *
     * @param horizontal The line of the marker is horizontal
     */
    private static Marker createMarker(final Configuration.Marker marker, final ValueAxis axis, final Configuration config, final boolean horizontal) {
        final Color color = marker.color() == null ? MARKER_COLOR : marker.color();
        final double from = parseValue(marker.from(), axis, config);

        final Marker result;
        if (marker.to() == null) {
            result = new ValueMarker(from, color, new BasicStroke(1.5f));
        } else {
            final double to = parseValue(marker.to(), axis, config);
            if (to < from) {
                throw new IllegalArgumentException("The marker from '" + marker.from() + "' to '" + marker.to() + "' has the wrong order.");
            }
            // the area is transparent, and the label is not
            result = new IntervalMarker(from, to, new Color(color.getRed(), color.getGreen(), color.getBlue(), INTERVAL_ALPHA));
        }
        result.setAlpha(1);

        if (marker.label() != null) {
            result.setLabel(marker.label());
            result.setLabelFont(getFont(axis.getTickLabelFont(), config, config.getTickLabelFontSize()));
            result.setLabelPaint(marker.to() == null ? color : color.darker());
            result.setLabelBackgroundColor(new Color(0, 0, 0, 0));
            if (marker.to() != null) {
                // inside the area
                result.setLabelAnchor(RectangleAnchor.TOP_LEFT);
                result.setLabelTextAnchor(TextAnchor.TOP_LEFT);
            } else if (horizontal) {
                result.setLabelAnchor(RectangleAnchor.TOP_RIGHT);
                result.setLabelTextAnchor(TextAnchor.BOTTOM_RIGHT);
            } else {
                result.setLabelAnchor(RectangleAnchor.TOP_RIGHT);
                result.setLabelTextAnchor(TextAnchor.TOP_LEFT);
            }
        }
        return result;
    }

    /**
     * The areas are behind the data, the lines are in front of it.
     */
    public static Layer getLayer(final Marker marker) {
        return marker instanceof IntervalMarker ? Layer.BACKGROUND : Layer.FOREGROUND;
    }

    /**
     * Some axes take all memory, or never end: JFreeChart creates a label for at least every 100 years on a time axis, and
     * Java (8 in particular) also calculates the part of a line that is far outside the image.
     */
    private static void verifyAxes(final Plot plot, final int imageSize) {
        for (final Plot subplot : getSubplots(plot)) {
            verifyAxes(subplot, imageSize);
        }
        for (final Axis axis : getAxes(plot)) {
            if (axis instanceof DateAxis && ((DateAxis) axis).getRange().getLength() > MAX_TIME_RANGE) {
                throw new IllegalArgumentException("The time axis is longer than 10000 years, please check the dates.");
            }
            if (axis instanceof ValueAxis && plot instanceof ValueAxisPlot) {
                final Range data = ((ValueAxisPlot) plot).getDataRange((ValueAxis) axis);
                if (data != null && (isFarOutside((ValueAxis) axis, data.getLowerBound(), imageSize) || isFarOutside((ValueAxis) axis, data.getUpperBound(), imageSize))) {
                    throw new IllegalArgumentException("The data is too far outside the lower and upper bound of an axis.");
                }
            }
        }
    }

    private static boolean isFarOutside(final ValueAxis axis, final double value, final int imageSize) {
        final double position = axis.valueToJava2D(value, new Rectangle2D.Double(0, 0, imageSize, imageSize), RectangleEdge.BOTTOM);
        return Math.abs(position) > MAX_DISTANCE;
    }

    /**
     * Make sure that the lines of all markers are visible.
     *
     * @param sharedDomainAxis Axis of a combined chart, null when each plot has its own axis
     * @param sharedRangeAxis  Axis of a combined chart, null when each plot has its own axis
     */
    private static void includeMarkers(final Plot plot, final @Nullable ValueAxis sharedDomainAxis, final @Nullable ValueAxis sharedRangeAxis) {
        final Axis domainAxis = getDomainAxis(plot);
        for (final Plot subplot : getSubplots(plot)) {
            includeMarkers(subplot, domainAxis instanceof ValueAxis ? (ValueAxis) domainAxis : null, getRangeAxis(plot));
        }
        if (plot instanceof XYPlot) {
            final XYPlot xyPlot = (XYPlot) plot;
            includeValues(xyPlot.getDomainAxis() == null ? sharedDomainAxis : xyPlot.getDomainAxis(), xyPlot.getDomainMarkers(Layer.FOREGROUND));
            for (int i = 0; i < Math.max(1, xyPlot.getRangeAxisCount()); i++) {
                includeValues(xyPlot.getRangeAxis(i) == null ? sharedRangeAxis : xyPlot.getRangeAxis(i), xyPlot.getRangeMarkers(i, Layer.FOREGROUND));
            }
        } else if (plot instanceof CategoryPlot) {
            final CategoryPlot categoryPlot = (CategoryPlot) plot;
            for (int i = 0; i < Math.max(1, categoryPlot.getRangeAxisCount()); i++) {
                includeValues(categoryPlot.getRangeAxis(i) == null ? sharedRangeAxis : categoryPlot.getRangeAxis(i),
                        categoryPlot.getRangeMarkers(i, Layer.FOREGROUND));
            }
        }
    }

    private static void includeValues(final @Nullable ValueAxis axis, final @Nullable Collection<?> markers) {
        if (axis != null && markers != null) {
            for (final Object marker : markers) {
                if (marker instanceof ValueMarker) {
                    final ValueMarker valueMarker = (ValueMarker) marker;
                    includeValue(axis, valueMarker.getValue());
                }
            }
        }
    }

    /**
     * Enlarge the calculated range of an axis, a configured range is not changed.
     */
    private static void includeValue(final ValueAxis axis, final double value) {
        final Range range = axis.getRange();
        if (axis.isAutoRange() && !range.contains(value)) {
            final double margin = 0.05 * Math.max(value - range.getLowerBound(), range.getUpperBound() - value);
            axis.setRange(Range.expandToInclude(range, value < range.getLowerBound() ? value - margin : value + margin), false, true);
        }
    }

    private static double parseValue(final String text, final ValueAxis axis, final Configuration config) {
        if (axis instanceof DateAxis) {
            return parseDate(text, config);
        }
        final Double number = DatasetBuilder.toNumber(text);
        if (number == null) {
            throw new IllegalArgumentException("The value '" + text + "' of a marker is not a number.");
        }
        return number;
    }

    private static long parseDate(final String text, final Configuration config) {
        final Long date = DatasetBuilder.parseDate(text, config.getTimeZone());
        if (date == null) {
            throw new IllegalArgumentException("The value '" + text + "' in the configuration is not a xs:dateTime or xs:date.");
        }
        return date;
    }

    // ---- parts of a plot

    private static List<? extends Plot> getSubplots(final Plot plot) {
        if (plot instanceof CombinedDomainXYPlot) {
            final CombinedDomainXYPlot combined = (CombinedDomainXYPlot) plot;
            return combined.getSubplots();
        } else if (plot instanceof CombinedRangeXYPlot) {
            final CombinedRangeXYPlot combined = (CombinedRangeXYPlot) plot;
            return combined.getSubplots();
        } else if (plot instanceof CombinedDomainCategoryPlot) {
            final CombinedDomainCategoryPlot combined = (CombinedDomainCategoryPlot) plot;
            return combined.getSubplots();
        } else if (plot instanceof CombinedRangeCategoryPlot) {
            final CombinedRangeCategoryPlot combined = (CombinedRangeCategoryPlot) plot;
            return combined.getSubplots();
        }
        return Collections.emptyList();
    }

    private static @Nullable Axis getDomainAxis(final Plot plot) {
        if (plot instanceof CategoryPlot) {
            final CategoryPlot categoryPlot = (CategoryPlot) plot;
            return categoryPlot.getDomainAxis();
        } else if (plot instanceof XYPlot) {
            final XYPlot xyPlot = (XYPlot) plot;
            return xyPlot.getDomainAxis();
        } else if (plot instanceof FastScatterPlot) {
            final FastScatterPlot scatterPlot = (FastScatterPlot) plot;
            return scatterPlot.getDomainAxis();
        }
        return null;
    }

    private static @Nullable ValueAxis getRangeAxis(final Plot plot) {
        if (plot instanceof CategoryPlot) {
            final CategoryPlot categoryPlot = (CategoryPlot) plot;
            return categoryPlot.getRangeAxis();
        } else if (plot instanceof XYPlot) {
            final XYPlot xyPlot = (XYPlot) plot;
            return xyPlot.getRangeAxis();
        } else if (plot instanceof FastScatterPlot) {
            final FastScatterPlot scatterPlot = (FastScatterPlot) plot;
            return scatterPlot.getRangeAxis();
        } else if (plot instanceof PolarPlot) {
            final PolarPlot polarPlot = (PolarPlot) plot;
            return polarPlot.getAxis();
        }
        return null;
    }

    private static List<Axis> getAxes(final Plot plot) {
        final List<Axis> axes = new ArrayList<>();
        axes.add(getDomainAxis(plot));
        axes.add(getRangeAxis(plot));
        // an OverlayChart has more range axes
        if (plot instanceof CategoryPlot) {
            final CategoryPlot categoryPlot = (CategoryPlot) plot;
            for (int i = 1; i < categoryPlot.getRangeAxisCount(); i++) {
                axes.add(categoryPlot.getRangeAxis(i));
            }
        } else if (plot instanceof XYPlot) {
            final XYPlot xyPlot = (XYPlot) plot;
            for (int i = 1; i < xyPlot.getRangeAxisCount(); i++) {
                axes.add(xyPlot.getRangeAxis(i));
            }
        }
        axes.removeIf(Objects::isNull);
        return axes;
    }
}
