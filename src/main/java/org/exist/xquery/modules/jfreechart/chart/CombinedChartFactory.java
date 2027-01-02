/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.chart;

import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.data.DatasetBuilder;
import org.exist.xquery.modules.jfreechart.style.ChartStyle;
import org.exist.xquery.modules.jfreechart.style.PieStyle;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.AxisLocation;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.CombinedDomainCategoryPlot;
import org.jfree.chart.plot.CombinedDomainXYPlot;
import org.jfree.chart.plot.CombinedRangeCategoryPlot;
import org.jfree.chart.plot.CombinedRangeXYPlot;
import org.jfree.chart.plot.DatasetRenderingOrder;
import org.jfree.chart.plot.Marker;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.ui.Layer;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.general.PieDataset;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.awt.Color;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Creates the charts that need more than one dataset.
 *
 * <p>The configuration has a chart element for each of the datasets, in the same order.</p>
 */
final class CombinedChartFactory {

    private static final String PIE_COMPARISON = "PieComparisonChart";
    static final Set<String> CHART_TYPES = Collections.unmodifiableSet(new HashSet<>(
            Arrays.asList("CombinedDomainChart", "CombinedRangeChart", "OverlayChart", PIE_COMPARISON)));

    // A difference of 20% or more has the brightest color
    private static final double MAX_DIFFERENCE = 0.2;
    private static final Color UNCHANGED = new Color(224, 224, 224);
    private static final Color INCREASE = new Color(0, 160, 0);
    private static final Color DECREASE = new Color(210, 0, 0);

    private CombinedChartFactory() {
    }

    static JFreeChart createChart(final String chartType, final Configuration config, final XMLStreamReader reader)
            throws XPathException, XMLStreamException {
        if (PIE_COMPARISON.equals(chartType)) {
            return createPieComparison(config, reader);
        }

        final List<Configuration.Chart> charts = config.getCharts();
        if (charts.isEmpty()) {
            throw new IllegalArgumentException("The configuration of a " + chartType + " needs \"charts\", with a map for each of the datasets.");
        }

        final List<Plot> plots = new ArrayList<>();
        final List<DatasetBuilder.ChildReader> readers = new ArrayList<>();
        for (final Configuration.Chart chart : charts) {
            if (CHART_TYPES.contains(chart.type())) {
                throw new IllegalArgumentException("A " + chart.type() + " cannot be a part of another chart.");
            }
            readers.add(child -> plots.add(JFreeChartFactory.createJFreeChart(chart.type(), chart.configuration(), child).getPlot()));
        }
        DatasetBuilder.readCombinedDataset(reader, readers);

        final Plot plot;
        if (plots.stream().allMatch(XYPlot.class::isInstance)) {
            plot = combineXYPlots(chartType, charts, plots.stream().map(XYPlot.class::cast).collect(Collectors.toList()));
        } else if (plots.stream().allMatch(CategoryPlot.class::isInstance)) {
            plot = combineCategoryPlots(chartType, charts, plots.stream().map(CategoryPlot.class::cast).collect(Collectors.toList()));
        } else {
            throw new IllegalArgumentException("These chart types cannot be combined: "
                    + String.join(", ", charts.stream().map(Configuration.Chart::type).collect(Collectors.toList())) + ".");
        }

        final JFreeChart chart = new JFreeChart(config.getTitle(), JFreeChart.DEFAULT_TITLE_FONT, plot, config.isGenerateLegend());
        // only for the title and the legend, the plots have been configured
        final JFreeChart example = ChartFactory.createPieChart("", null);
        chart.setBackgroundPaint(example.getBackgroundPaint());
        if (chart.getTitle() != null) {
            chart.getTitle().setFont(example.getTitle().getFont());
        }
        if (chart.getLegend() != null) {
            chart.getLegend().setItemFont(example.getLegend().getItemFont());
        }
        return chart;
    }

    private static Plot combineXYPlots(final String chartType, final List<Configuration.Chart> charts, final List<XYPlot> plots) {
        final XYPlot first = plots.get(0);
        if (!"CombinedRangeChart".equals(chartType)) {
            verifyAxes(plots.stream().map(XYPlot::getDomainAxis).collect(Collectors.toList()));
        }
        switch (chartType) {
            case "CombinedDomainChart": {
                final CombinedDomainXYPlot combined = new CombinedDomainXYPlot(first.getDomainAxis());
                for (int i = 0; i < plots.size(); i++) {
                    combined.add(plots.get(i), charts.get(i).weight());
                }
                combined.setOrientation(first.getOrientation());
                return combined;
            }
            case "CombinedRangeChart": {
                final CombinedRangeXYPlot combined = new CombinedRangeXYPlot(first.getRangeAxis());
                for (int i = 0; i < plots.size(); i++) {
                    combined.add(plots.get(i), charts.get(i).weight());
                }
                combined.setOrientation(first.getOrientation());
                return combined;
            }
            default: {
                for (int i = 1; i < plots.size(); i++) {
                    final XYPlot plot = plots.get(i);
                    first.setDataset(i, plot.getDataset());
                    first.setRenderer(i, plot.getRenderer());
                    for (final Marker marker : getMarkers(plot.getDomainMarkers(Layer.FOREGROUND), plot.getDomainMarkers(Layer.BACKGROUND))) {
                        first.addDomainMarker(marker, ChartStyle.getLayer(marker));
                    }
                    for (final Marker marker : getMarkers(plot.getRangeMarkers(Layer.FOREGROUND), plot.getRangeMarkers(Layer.BACKGROUND))) {
                        first.addRangeMarker(charts.get(i).sharedRangeAxis() ? 0 : i, marker, ChartStyle.getLayer(marker));
                    }
                    if (!charts.get(i).sharedRangeAxis()) {
                        first.setRangeAxis(i, plot.getRangeAxis());
                        first.setRangeAxisLocation(i, AxisLocation.BOTTOM_OR_RIGHT);
                        first.mapDatasetToRangeAxis(i, i);
                    }
                }
                // the last one is on top
                first.setDatasetRenderingOrder(DatasetRenderingOrder.FORWARD);
                return first;
            }
        }
    }

    private static Plot combineCategoryPlots(final String chartType, final List<Configuration.Chart> charts, final List<CategoryPlot> plots) {
        final CategoryPlot first = plots.get(0);
        if ("CombinedRangeChart".equals(chartType)) {
            verifyAxes(plots.stream().map(CategoryPlot::getRangeAxis).collect(Collectors.toList()));
        }
        switch (chartType) {
            case "CombinedDomainChart": {
                final CombinedDomainCategoryPlot combined = new CombinedDomainCategoryPlot(first.getDomainAxis());
                for (int i = 0; i < plots.size(); i++) {
                    combined.add(plots.get(i), charts.get(i).weight());
                }
                combined.setOrientation(first.getOrientation());
                return combined;
            }
            case "CombinedRangeChart": {
                final CombinedRangeCategoryPlot combined = new CombinedRangeCategoryPlot(first.getRangeAxis());
                for (int i = 0; i < plots.size(); i++) {
                    combined.add(plots.get(i), charts.get(i).weight());
                }
                combined.setOrientation(first.getOrientation());
                return combined;
            }
            default: {
                for (int i = 1; i < plots.size(); i++) {
                    final CategoryPlot plot = plots.get(i);
                    first.setDataset(i, plot.getDataset());
                    first.setRenderer(i, plot.getRenderer());
                    for (final Marker marker : getMarkers(plot.getRangeMarkers(Layer.FOREGROUND), plot.getRangeMarkers(Layer.BACKGROUND))) {
                        first.addRangeMarker(charts.get(i).sharedRangeAxis() ? 0 : i, marker, ChartStyle.getLayer(marker));
                    }
                    if (!charts.get(i).sharedRangeAxis()) {
                        first.setRangeAxis(i, plot.getRangeAxis());
                        first.setRangeAxisLocation(i, AxisLocation.BOTTOM_OR_RIGHT);
                        first.mapDatasetToRangeAxis(i, i);
                    }
                }
                first.setDatasetRenderingOrder(DatasetRenderingOrder.FORWARD);
                return first;
            }
        }
    }

    private static List<Marker> getMarkers(final Collection<?> foreground, final Collection<?> background) {
        final List<Marker> markers = new ArrayList<>();
        for (final Collection<?> collection : Arrays.asList(background, foreground)) {
            if (collection != null) {
                collection.forEach(marker -> markers.add((Marker) marker));
            }
        }
        return markers;
    }

    /**
     * A shared axis cannot have both dates and numbers.
     */
    private static void verifyAxes(final List<ValueAxis> axes) {
        if (axes.stream().map(DateAxis.class::isInstance).distinct().count() > 1) {
            throw new IllegalArgumentException("Charts with dates cannot share an axis with charts that have numbers.");
        }
    }

    /**
     * The first dataset has the current values, the second one the previous values.
     */
    private static JFreeChart createPieComparison(final Configuration config, final XMLStreamReader reader)
            throws XPathException, XMLStreamException {
        final List<PieDataset<String>> datasets = new ArrayList<>();
        final DatasetBuilder.ChildReader childReader = child -> datasets.add(DatasetBuilder.readPieDataset(child));
        DatasetBuilder.readCombinedDataset(reader, Arrays.asList(childReader, childReader));

        // JFreeChart can do this too, but its theme removes the colors
        final PieDataset<String> previous = datasets.get(1);
        final DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        final Map<String, Color> colors = new LinkedHashMap<>();
        final NumberFormat format = new DecimalFormat("+0%;-0%");
        for (final String key : datasets.get(0).getKeys()) {
            final Number value = datasets.get(0).getValue(key);
            final Number previousValue = previous.getIndex(key) < 0 ? null : previous.getValue(key);
            final double previousNumber = previousValue == null ? 0 : previousValue.doubleValue();
            final boolean isNew = previousNumber == 0;
            final double difference = value == null ? 0 : isNew ? 1 : value.doubleValue() / previousNumber - 1;
            final String label = key + (isNew ? " (new)" : value == null ? "" : " (" + format.format(difference) + ")");
            dataset.setValue(label, value);
            colors.put(label, getDifferenceColor(difference));
        }

        final JFreeChart chart = ChartFactory.createPieChart(config.getTitle(), dataset,
                config.isGenerateLegend(), config.isGenerateTooltips(), config.isGenerateUrls());
        final PiePlot<?> plot = (PiePlot<?>) chart.getPlot();
        colors.forEach(plot::setSectionPaint);
        PieStyle.setPieChartParameters(chart, config);
        return chart;
    }

    private static Color getDifferenceColor(final double difference) {
        final Color target = difference < 0 ? DECREASE : INCREASE;
        final double fraction = Math.min(1, Math.abs(difference) / MAX_DIFFERENCE);
        return new Color(
                (int) Math.round(UNCHANGED.getRed() + (target.getRed() - UNCHANGED.getRed()) * fraction),
                (int) Math.round(UNCHANGED.getGreen() + (target.getGreen() - UNCHANGED.getGreen()) * fraction),
                (int) Math.round(UNCHANGED.getBlue() + (target.getBlue() - UNCHANGED.getBlue()) * fraction));
    }
}
