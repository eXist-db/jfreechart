/*
 * SPDX-FileCopyrightText: 2009-2015 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.exist.xquery.XPathException;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.CyclicNumberAxis;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.SubCategoryAxis;
import org.jfree.chart.axis.SymbolAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.labels.CategoryItemLabelGenerator;
import org.jfree.chart.labels.StandardCategoryToolTipGenerator;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.FastScatterPlot;
import org.jfree.chart.plot.MultiplePiePlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.PolarPlot;
import org.jfree.chart.plot.SpiderWebPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.plot.flow.FlowPlot;
import org.jfree.chart.renderer.AbstractRenderer;
import org.jfree.chart.renderer.category.CategoryItemRenderer;
import org.jfree.chart.renderer.category.CategoryStepRenderer;
import org.jfree.chart.renderer.category.GroupedStackedBarRenderer;
import org.jfree.chart.renderer.category.IntervalBarRenderer;
import org.jfree.chart.renderer.category.LayeredBarRenderer;
import org.jfree.chart.renderer.category.LevelRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.MinMaxCategoryRenderer;
import org.jfree.chart.renderer.category.ScatterRenderer;
import org.jfree.chart.renderer.category.StatisticalBarRenderer;
import org.jfree.chart.renderer.category.StatisticalLineAndShapeRenderer;
import org.jfree.chart.renderer.xy.CandlestickRenderer;
import org.jfree.chart.renderer.xy.ClusteredXYBarRenderer;
import org.jfree.chart.renderer.xy.CyclicXYItemRenderer;
import org.jfree.chart.renderer.xy.DeviationRenderer;
import org.jfree.chart.renderer.xy.DeviationStepRenderer;
import org.jfree.chart.renderer.xy.SamplingXYLineRenderer;
import org.jfree.chart.renderer.xy.StackedXYBarRenderer;
import org.jfree.chart.renderer.xy.VectorRenderer;
import org.jfree.chart.renderer.xy.XYBarRenderer;
import org.jfree.chart.renderer.xy.XYBezierRenderer;
import org.jfree.chart.renderer.xy.XYBoxAndWhiskerRenderer;
import org.jfree.chart.renderer.xy.XYDifferenceRenderer;
import org.jfree.chart.renderer.xy.XYDotRenderer;
import org.jfree.chart.renderer.xy.XYErrorRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.renderer.xy.XYSplineRenderer;
import org.jfree.chart.title.LegendTitle;
import org.jfree.chart.title.TextTitle;
import org.jfree.chart.ui.RectangleEdge;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.category.IntervalCategoryDataset;
import org.jfree.data.flow.FlowDataset;
import org.jfree.data.general.PieDataset;
import org.jfree.data.general.ValueDataset;
import org.jfree.data.statistics.BoxAndWhiskerCategoryDataset;
import org.jfree.data.statistics.BoxAndWhiskerXYDataset;
import org.jfree.data.xy.IntervalXYDataset;
import org.jfree.data.xy.OHLCDataset;
import org.jfree.data.xy.DefaultTableXYDataset;
import org.jfree.data.xy.TableXYDataset;
import org.jfree.data.xy.WindDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.data.xy.XYZDataset;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.awt.Color;
import java.lang.reflect.Constructor;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * Wrapper for JFreeChart's ChartFactory.
 *
 * @author Dannes Wessels (dizzzz@exist-db.org)
 * @author Andrzej Taramina (andrzej@chaeron.com)
 * @author Leif-Jöran Olsson (ljo@exist-db.org)
 */
public class JFreeChartFactory {

    private static final Logger LOGGER = LogManager.getLogger(JFreeChartFactory.class);

    /**
     * Description of the supported chart types.
     */
    static final String CHART_TYPES = "CategoryDataset: AreaChart BarChart CategoryStepChart GroupedStackedBarChart " +
            "LayeredBarChart LevelChart LineChart MinMaxChart MultiplePieChart MultiplePieChart3D SpiderWebChart StackedAreaChart StackedBarChart WaterfallChart. " +
            "PieDataset: PieChart PieChart3D RingChart. " +
            "XYDataset: ClusteredXYBarChart CyclicXYLineChart FastScatterPlot PolarChart SamplingXYLineChart ScatterPlot " +
            "StackedXYAreaChart StackedXYBarChart XYAreaChart XYBarChart XYBezierChart XYDifferenceChart XYLineChart " +
            "XYSplineChart XYStepAreaChart XYStepChart. " +
            "XYDataset with xs:dateTime or xs:date values for X: TimeSeriesBarChart TimeSeriesChart. " +
            "XYZDataset: BubbleChart ColorScatterPlot HeatMapChart WaferMapChart. " +
            "YIntervalDataset: DeviationChart DeviationStepChart XYErrorChart XYIntervalBarChart. " +
            "StatisticalDataset: StatisticalBarChart StatisticalLineChart. " +
            "IntervalDataset: IntervalBarChart. " +
            "OHLCDataset: CandlestickChart HighLowChart. " +
            "WindDataset: WindPlot. " +
            "TaskDataset: GanttChart. " +
            "HistogramDataset: Histogram. " +
            "BoxAndWhiskerDataset: BoxAndWhiskerChart CategoryScatterPlot. " +
            "BoxAndWhiskerXYDataset: XYBoxAndWhiskerChart. " +
            "VectorDataset: VectorPlot. " +
            "CombinedDataset: CombinedDomainChart CombinedRangeChart OverlayChart PieComparisonChart. " +
            "ValueDataset: CompassChart DialChart MeterChart ThermometerChart. " +
            "FlowDataset: FlowChart. " +
            "BarChart3D, LineChart3D and StackedBarChart3D are rendered as the chart without 3D.";

    // Areas of the XYDifferenceChart where the first series is above, and below, the second one
    private static final Color POSITIVE_COLOR = new Color(0, 160, 0, 96);
    private static final Color NEGATIVE_COLOR = new Color(200, 0, 0, 96);

    /**
     * Create JFreeChart graph using the supplied parameters.
     *
     * @param chartType One of the many chart types.
     * @param conf      Chart configuration
     * @param reader    Reader for the chart data
     * @return Initialized chart.
     * @throws org.exist.xquery.XPathException Thrown when something unexpected happens
     * @throws XMLStreamException              Thrown when the chart data cannot be read
     * @throws IllegalArgumentException        Thrown when the chart type is unknown, or the chart data is not valid for it
     */
    public static JFreeChart createJFreeChart(final String chartType, final Configuration conf, final XMLStreamReader reader)
            throws XPathException, XMLStreamException {

        LOGGER.debug("Generating " + chartType);

        if (CombinedChartFactory.CHART_TYPES.contains(chartType)) {
            final JFreeChart combinedChart = CombinedChartFactory.createChart(chartType, conf, reader);
            setCommonParameters(combinedChart, conf);
            // the plots have their own configuration
            if (combinedChart.getPlot() instanceof PiePlot) {
                ChartStyle.applyToPlot(combinedChart.getPlot(), conf);
            }
            ChartStyle.applyToChart(combinedChart, conf);
            return combinedChart;
        }

        // Several of the other dataset types are a variant of a CategoryDataset or XYDataset. The first switch reads
        // the dataset that the second switch needs for the same chart type, the others remain null.
        CategoryDataset categoryDataset = null;
        PieDataset pieDataset = null;
        XYDataset xyDataset = null;
        XYZDataset xyzDataset = null;
        ValueDataset valueDataset = null;
        FlowDataset<String> flowDataset = null;

        switch (chartType) {
            case "PieChart":
            case "PieChart3D":
            case "RingChart":
                LOGGER.debug("Reading PieDataset");
                pieDataset = DatasetBuilder.readPieDataset(reader);
                break;
            case "CyclicXYLineChart":
            case "FastScatterPlot":
            case "PolarChart":
            case "SamplingXYLineChart":
            case "ScatterPlot":
            case "XYAreaChart":
            case "XYBarChart":
            case "XYBezierChart":
            case "XYLineChart":
            case "XYSplineChart":
            case "XYStepAreaChart":
            case "XYStepChart":
                LOGGER.debug("Reading XYDataset");
                xyDataset = DatasetBuilder.readXYDataset(reader);
                break;
            case "XYDifferenceChart":
                LOGGER.debug("Reading XYDataset");
                xyDataset = DatasetBuilder.readXYDataset(reader);
                if (xyDataset.getSeriesCount() != 1 && xyDataset.getSeriesCount() != 2) {
                    throw new IllegalArgumentException("The XYDifferenceChart needs one or two <Series>, but found " + xyDataset.getSeriesCount() + ".");
                }
                break;
            case "ClusteredXYBarChart":
                LOGGER.debug("Reading XYDataset for bars");
                final XYSeriesCollection barDataset = (XYSeriesCollection) DatasetBuilder.readXYDataset(reader);
                barDataset.setIntervalWidth(IntervalFactory.getBarWidth(barDataset, conf.getBarWidth()));
                xyDataset = barDataset;
                break;
            case "TimeSeriesBarChart":
                LOGGER.debug("Reading XYDataset with dates for bars");
                final XYSeriesCollection timeDataset = (XYSeriesCollection) DatasetBuilder.readTimeSeriesDataset(reader, conf.getTimeZone());
                timeDataset.setIntervalWidth(IntervalFactory.getBarWidth(timeDataset, conf.getBarWidth()));
                xyDataset = timeDataset;
                break;
            case "StackedXYBarChart":
                LOGGER.debug("Reading XYDataset for stacked bars");
                final DefaultTableXYDataset tableDataset = DatasetBuilder.readTableXYDataset(reader);
                tableDataset.setIntervalWidth(IntervalFactory.getBarWidth(tableDataset, conf.getBarWidth()));
                xyDataset = tableDataset;
                break;
            case "VectorPlot":
                LOGGER.debug("Reading VectorDataset");
                xyDataset = DatasetBuilder.readVectorDataset(reader);
                break;
            case "XYBoxAndWhiskerChart":
                LOGGER.debug("Reading BoxAndWhiskerXYDataset");
                xyDataset = DatasetBuilder.readBoxAndWhiskerXYDataset(reader, conf.getTimeZone());
                break;
            case "CategoryScatterPlot":
                LOGGER.debug("Reading BoxAndWhiskerDataset, for the values");
                categoryDataset = DatasetBuilder.readMultiValueDataset(reader);
                break;
            case "GroupedStackedBarChart":
                LOGGER.debug("Reading CategoryDataset with groups");
                categoryDataset = DatasetBuilder.readGroupedCategoryDataset(reader);
                break;
            case "StackedXYAreaChart":
                LOGGER.debug("Reading XYDataset for stacked values");
                xyDataset = DatasetBuilder.readTableXYDataset(reader);
                break;
            case "StatisticalBarChart":
            case "StatisticalLineChart":
                LOGGER.debug("Reading StatisticalDataset");
                categoryDataset = DatasetBuilder.readStatisticalDataset(reader);
                break;
            case "IntervalBarChart":
                LOGGER.debug("Reading IntervalDataset");
                categoryDataset = DatasetBuilder.readIntervalDataset(reader);
                break;
            case "DeviationChart":
            case "DeviationStepChart":
            case "XYErrorChart":
            case "XYIntervalBarChart":
                LOGGER.debug("Reading YIntervalDataset");
                xyDataset = DatasetBuilder.readYIntervalDataset(reader);
                break;
            case "CandlestickChart":
            case "HighLowChart":
                LOGGER.debug("Reading OHLCDataset");
                xyDataset = DatasetBuilder.readOHLCDataset(reader, conf.getTimeZone());
                break;
            case "WindPlot":
                LOGGER.debug("Reading WindDataset");
                xyDataset = DatasetBuilder.readWindDataset(reader, conf.getTimeZone());
                break;
            case "Histogram":
                LOGGER.debug("Reading HistogramDataset");
                xyDataset = DatasetBuilder.readHistogramDataset(reader, conf.getHistogramBins());
                break;
            case "GanttChart":
                LOGGER.debug("Reading TaskDataset");
                categoryDataset = DatasetBuilder.readTaskDataset(reader, conf.getTimeZone());
                break;
            case "BoxAndWhiskerChart":
                LOGGER.debug("Reading BoxAndWhiskerDataset");
                categoryDataset = DatasetBuilder.readBoxAndWhiskerDataset(reader);
                break;
            case "CompassChart":
            case "DialChart":
            case "MeterChart":
            case "ThermometerChart":
                LOGGER.debug("Reading ValueDataset");
                valueDataset = DatasetBuilder.readValueDataset(reader);
                break;
            case "FlowChart":
                LOGGER.debug("Reading FlowDataset");
                flowDataset = DatasetBuilder.readFlowDataset(reader);
                break;
            case "TimeSeriesChart":
                LOGGER.debug("Reading XYDataset with dates");
                xyDataset = DatasetBuilder.readTimeSeriesDataset(reader, conf.getTimeZone());
                break;
            case "BubbleChart":
            case "ColorScatterPlot":
            case "HeatMapChart":
            case "WaferMapChart":
                LOGGER.debug("Reading XYZDataset");
                xyzDataset = DatasetBuilder.readXYZDataset(reader);
                break;
            case "AreaChart":
            case "BarChart":
            case "BarChart3D":
            case "LineChart":
            case "LineChart3D":
            case "CategoryStepChart":
            case "LayeredBarChart":
            case "LevelChart":
            case "MinMaxChart":
            case "MultiplePieChart":
            case "MultiplePieChart3D":
            case "SpiderWebChart":
            case "StackedAreaChart":
            case "StackedBarChart":
            case "StackedBarChart3D":
            case "WaterfallChart":
                LOGGER.debug("Reading CategoryDataset");
                categoryDataset = DatasetBuilder.readCategoryDataset(reader);
                break;
            default:
                throw new IllegalArgumentException("Unknown chart type '" + chartType + "'. Supported chart types: " + CHART_TYPES);
        }

        // Return chart
        final JFreeChart chart;

        // Big chart type switch, case sensitive now
        switch (chartType) {

            case "AreaChart":
                chart = ChartFactory.createAreaChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                setCategoryChartParameters(chart, conf);
                break;

            // JFreeChart 1.5 does not have the 3D variants of these charts anymore
            case "BarChart":
            case "BarChart3D":
                chart = ChartFactory.createBarChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setCategoryChartParameters(chart, conf);
                break;

            case "LineChart":
            case "LineChart3D":
                chart = ChartFactory.createLineChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setCategoryChartParameters(chart, conf);
                break;

            case "MultiplePieChart":
                chart = ChartFactory.createMultiplePieChart(
                        conf.getTitle(), categoryDataset, conf.getOrder(),
                        conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPieChartParameters(chart, conf);
                break;

            case "MultiplePieChart3D":
                chart = ChartFactory.createMultiplePieChart3D(
                        conf.getTitle(), categoryDataset, conf.getOrder(),
                        conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPieChartParameters(chart, conf);
                break;

            case "PieChart":
                chart = ChartFactory.createPieChart(
                        conf.getTitle(), pieDataset,
                        conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPieChartParameters(chart, conf);
                break;

            case "PieChart3D":
                chart = ChartFactory.createPieChart3D(
                        conf.getTitle(), pieDataset,
                        conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPieChartParameters(chart, conf);
                break;

            case "RingChart":
                chart = ChartFactory.createRingChart(
                        conf.getTitle(), pieDataset,
                        conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPieChartParameters(chart, conf);
                break;

            case "SpiderWebChart":
                final SpiderWebPlot plot = new SpiderWebPlot(categoryDataset);
                if (conf.isGenerateTooltips()) {
                    plot.setToolTipGenerator(new StandardCategoryToolTipGenerator());
                }
                chart = new JFreeChart(conf.getTitle(), JFreeChart.DEFAULT_TITLE_FONT, plot, false);

                if (conf.isGenerateLegend()) {
                    final LegendTitle legend = new LegendTitle(plot);
                    legend.setPosition(RectangleEdge.BOTTOM);
                    chart.addSubtitle(legend);
                } else {
                    final TextTitle subTitle = new TextTitle(" ");
                    subTitle.setPosition(RectangleEdge.BOTTOM);
                    chart.addSubtitle(subTitle);
                }

                setCategoryChartParameters(chart, conf);
                break;

            case "StackedAreaChart":
                chart = ChartFactory.createStackedAreaChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setCategoryChartParameters(chart, conf);
                break;

            case "StackedBarChart":
            case "StackedBarChart3D":
                chart = ChartFactory.createStackedBarChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setCategoryChartParameters(chart, conf);
                break;

            case "WaterfallChart":
                chart = ChartFactory.createWaterfallChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setCategoryChartParameters(chart, conf);
                break;
            case "ScatterPlot":
                chart = ChartFactory.createScatterPlot(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "XYAreaChart":
                chart = ChartFactory.createXYAreaChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "XYBarChart":
                if (conf.getBarWidth() != null) {
                    // the default width is 1
                    final XYSeriesCollection barSeries = (XYSeriesCollection) requireNonNull(xyDataset);
                    barSeries.setIntervalWidth(IntervalFactory.getBarWidth(barSeries, conf.getBarWidth()));
                }
                chart = ChartFactory.createXYBarChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), false,
                        conf.getRangeAxisLabel(), (IntervalXYDataset) xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "XYLineChart":
                chart = ChartFactory.createXYLineChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "TimeSeriesChart":
                // time always runs from left to right, regardless of the orientation
                chart = ChartFactory.createTimeSeriesChart(
                        conf.getTitle(), conf.getTimeAxisLabel(), conf.getValueAxisLabel(), xyDataset,
                        conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setTimeSeriesParameters(chart, conf);
                break;
            case "BubbleChart":
                chart = ChartFactory.createBubbleChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyzDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "StackedXYAreaChart":
                chart = ChartFactory.createStackedXYAreaChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), (TableXYDataset) xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "XYStepChart":
                chart = ChartFactory.createXYStepChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                // JFreeChart uses dates on the domain axis, and whole numbers on the range axis
                chart.getXYPlot().setDomainAxis(createNumberAxis(chart.getXYPlot().getDomainAxis()));
                chart.getXYPlot().getRangeAxis().setStandardTickUnits(NumberAxis.createStandardTickUnits());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "XYStepAreaChart":
                chart = ChartFactory.createXYStepAreaChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "XYSplineChart":
                chart = ChartFactory.createXYLineChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getXYPlot().setRenderer(new XYSplineRenderer());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "XYDifferenceChart":
                chart = ChartFactory.createXYLineChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getXYPlot().setRenderer(new XYDifferenceRenderer(POSITIVE_COLOR, NEGATIVE_COLOR, false));

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "DeviationChart":
                chart = ChartFactory.createXYLineChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getXYPlot().setRenderer(new DeviationRenderer(true, false));

                setPlotAndNumberAxisParameters(chart, conf);
                setDeviationColors(chart);
                break;
            case "Histogram":
                chart = ChartFactory.createHistogram(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), (IntervalXYDataset) xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "CandlestickChart":
                chart = ChartFactory.createCandlestickChart(
                        conf.getTitle(), conf.getTimeAxisLabel(), conf.getValueAxisLabel(), (OHLCDataset) xyDataset,
                        conf.isGenerateLegend());
                // the bars cannot be drawn when there are no volumes
                ((CandlestickRenderer) chart.getXYPlot().getRenderer()).setDrawVolume(hasVolume((OHLCDataset) requireNonNull(xyDataset)));

                setTimeSeriesParameters(chart, conf);
                break;
            case "HighLowChart":
                chart = ChartFactory.createHighLowChart(
                        conf.getTitle(), conf.getTimeAxisLabel(), conf.getValueAxisLabel(), (OHLCDataset) xyDataset,
                        conf.isGenerateLegend());

                setTimeSeriesParameters(chart, conf);
                break;
            case "WindPlot":
                chart = ChartFactory.createWindPlot(
                        conf.getTitle(), conf.getTimeAxisLabel(), conf.getValueAxisLabel(), (WindDataset) xyDataset,
                        conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setTimeSeriesParameters(chart, conf);
                break;
            case "PolarChart":
                chart = ChartFactory.createPolarChart(
                        conf.getTitle(), xyDataset,
                        conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setPolarParameters(chart, conf);
                break;
            case "GanttChart":
                // time always runs from left to right, regardless of the orientation
                chart = ChartFactory.createGanttChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getTimeAxisLabel(), (IntervalCategoryDataset) categoryDataset,
                        conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setCategoryChartParameters(chart, conf);
                setTimeAxisParameters((DateAxis) chart.getCategoryPlot().getRangeAxis(), conf);
                break;
            case "BoxAndWhiskerChart":
                chart = ChartFactory.createBoxAndWhiskerChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), (BoxAndWhiskerCategoryDataset) categoryDataset,
                        conf.isGenerateLegend());
                chart.getCategoryPlot().setOrientation(conf.getOrientation());

                setCategoryChartParameters(chart, conf);
                break;
            case "DialChart":
                chart = createChart(GaugeFactory.createDialPlot(requireNonNull(valueDataset), conf), conf);
                break;
            case "MeterChart":
                chart = createChart(GaugeFactory.createMeterPlot(requireNonNull(valueDataset), conf), conf);
                break;
            case "ThermometerChart":
                chart = createChart(GaugeFactory.createThermometerPlot(requireNonNull(valueDataset), conf), conf);
                break;
            case "CompassChart":
                chart = createChart(GaugeFactory.createCompassPlot(requireNonNull(valueDataset), conf), conf);
                break;
            case "StatisticalBarChart":
                chart = ChartFactory.createBarChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getCategoryPlot().setRenderer(new StatisticalBarRenderer());
                ChartFactory.getChartTheme().apply(chart);

                setCategoryChartParameters(chart, conf);
                break;
            case "StatisticalLineChart":
                chart = ChartFactory.createLineChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getCategoryPlot().setRenderer(new StatisticalLineAndShapeRenderer(true, true));
                ChartFactory.getChartTheme().apply(chart);

                setCategoryChartParameters(chart, conf);
                break;
            case "IntervalBarChart":
                chart = ChartFactory.createBarChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getCategoryPlot().setRenderer(new IntervalBarRenderer());
                ChartFactory.getChartTheme().apply(chart);

                setCategoryChartParameters(chart, conf);
                break;
            case "XYErrorChart":
                chart = ChartFactory.createScatterPlot(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                final XYErrorRenderer errorRenderer = new XYErrorRenderer();
                errorRenderer.setDrawXError(false);
                chart.getXYPlot().setRenderer(errorRenderer);

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "XYIntervalBarChart":
                chart = ChartFactory.createXYBarChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), false,
                        conf.getRangeAxisLabel(), IntervalFactory.addWidth((IntervalXYDataset) requireNonNull(xyDataset), conf.getBarWidth()),
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                ((XYBarRenderer) chart.getXYPlot().getRenderer()).setUseYInterval(true);
                // calculate the range again, with the intervals
                chart.getXYPlot().getRangeAxis().configure();

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "HeatMapChart":
            case "ColorScatterPlot":
                // the usual legend shows the series, these charts need the colors
                chart = ChartFactory.createScatterPlot(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyzDataset,
                        conf.getOrientation(), false, conf.isGenerateTooltips(), conf.isGenerateUrls());
                final ColorMap colorMap = new ColorMap(requireNonNull(xyzDataset), conf);
                final XYPlot colorPlot = chart.getXYPlot();
                if ("HeatMapChart".equals(chartType)) {
                    colorPlot.setRenderer(colorMap.createBlockRenderer());
                    for (final ValueAxis axis : Arrays.asList(colorPlot.getDomainAxis(), colorPlot.getRangeAxis())) {
                        axis.setLowerMargin(0);
                        axis.setUpperMargin(0);
                    }
                } else {
                    colorPlot.setRenderer(colorMap.createShapeRenderer());
                }
                if (conf.isGenerateLegend()) {
                    chart.addSubtitle(colorMap.createLegend(conf.getValueAxisLabel(), colorPlot.getRangeAxis()));
                }

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "MinMaxChart":
                chart = ChartFactory.createBarChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                final MinMaxCategoryRenderer minMaxRenderer = new MinMaxCategoryRenderer();
                minMaxRenderer.setDrawLines(false);
                chart.getCategoryPlot().setRenderer(minMaxRenderer);
                ChartFactory.getChartTheme().apply(chart);

                setCategoryChartParameters(chart, conf);
                break;
            case "LayeredBarChart":
                chart = ChartFactory.createBarChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getCategoryPlot().setRenderer(createLayeredBarRenderer(requireNonNull(categoryDataset).getRowCount()));
                ChartFactory.getChartTheme().apply(chart);

                setCategoryChartParameters(chart, conf);
                break;
            case "LevelChart":
                chart = ChartFactory.createBarChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getCategoryPlot().setRenderer(new LevelRenderer());
                ChartFactory.getChartTheme().apply(chart);

                setCategoryChartParameters(chart, conf);
                break;
            case "CategoryStepChart":
                chart = ChartFactory.createLineChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getCategoryPlot().setRenderer(new CategoryStepRenderer(true));
                ChartFactory.getChartTheme().apply(chart);

                setCategoryChartParameters(chart, conf);
                break;
            case "CategoryScatterPlot":
                chart = ChartFactory.createLineChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getCategoryPlot().setRenderer(new ScatterRenderer());
                ChartFactory.getChartTheme().apply(chart);

                setCategoryChartParameters(chart, conf);
                break;
            case "GroupedStackedBarChart":
                chart = ChartFactory.createStackedBarChart(
                        conf.getTitle(), conf.getCategoryAxisLabel(), conf.getValueAxisLabel(), categoryDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                final GroupedCategoryDataset groupedDataset = (GroupedCategoryDataset) requireNonNull(categoryDataset);
                final GroupedStackedBarRenderer groupedRenderer = new GroupedStackedBarRenderer();
                groupedRenderer.setSeriesToGroupMap(groupedDataset.createGroupMap());
                chart.getCategoryPlot().setRenderer(groupedRenderer);
                final SubCategoryAxis groupAxis = new SubCategoryAxis(conf.getCategoryAxisLabel());
                groupedDataset.getGroups().forEach(groupAxis::addSubCategory);
                chart.getCategoryPlot().setDomainAxis(groupAxis);
                ChartFactory.getChartTheme().apply(chart);

                setCategoryChartParameters(chart, conf);
                break;
            case "XYBezierChart":
                chart = ChartFactory.createXYLineChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getXYPlot().setRenderer(new XYBezierRenderer());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "SamplingXYLineChart":
                chart = ChartFactory.createXYLineChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getXYPlot().setRenderer(new SamplingXYLineRenderer());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "VectorPlot":
                chart = ChartFactory.createXYLineChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getXYPlot().setRenderer(new VectorRenderer());

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "DeviationStepChart":
                chart = ChartFactory.createXYLineChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getXYPlot().setRenderer(new DeviationStepRenderer(true, false));

                setPlotAndNumberAxisParameters(chart, conf);
                setDeviationColors(chart);
                break;
            case "CyclicXYLineChart":
                if (conf.getDomainCyclePeriod() == null) {
                    throw new IllegalArgumentException("The CyclicXYLineChart needs a domainCyclePeriod in the configuration.");
                }
                chart = ChartFactory.createXYLineChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), conf.getRangeAxisLabel(), xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getXYPlot().setRenderer(new CyclicXYItemRenderer());
                final CyclicNumberAxis cyclicAxis = new CyclicNumberAxis(conf.getDomainCyclePeriod());
                copyAxisStyle(chart.getXYPlot().getDomainAxis(), cyclicAxis);
                chart.getXYPlot().setDomainAxis(cyclicAxis);

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "ClusteredXYBarChart":
                chart = ChartFactory.createXYBarChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), false,
                        conf.getRangeAxisLabel(), (IntervalXYDataset) xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getXYPlot().setRenderer(new ClusteredXYBarRenderer());
                ChartFactory.getChartTheme().apply(chart);

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "StackedXYBarChart":
                chart = ChartFactory.createXYBarChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), false,
                        conf.getRangeAxisLabel(), (IntervalXYDataset) xyDataset,
                        conf.getOrientation(), conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());
                chart.getXYPlot().setRenderer(new StackedXYBarRenderer());
                ChartFactory.getChartTheme().apply(chart);

                setPlotAndNumberAxisParameters(chart, conf);
                break;
            case "TimeSeriesBarChart":
                chart = ChartFactory.createXYBarChart(
                        conf.getTitle(), conf.getTimeAxisLabel(), true,
                        conf.getValueAxisLabel(), (IntervalXYDataset) xyDataset,
                        PlotOrientation.VERTICAL, conf.isGenerateLegend(), conf.isGenerateTooltips(), conf.isGenerateUrls());

                setTimeSeriesParameters(chart, conf);
                break;
            case "XYBoxAndWhiskerChart":
                chart = ChartFactory.createBoxAndWhiskerChart(
                        conf.getTitle(), conf.getTimeAxisLabel(), conf.getValueAxisLabel(), (BoxAndWhiskerXYDataset) xyDataset,
                        conf.isGenerateLegend());

                setTimeSeriesParameters(chart, conf);
                final List<Color> boxColors = getSeriesColors(conf);
                if (!boxColors.isEmpty()) {
                    ((XYBoxAndWhiskerRenderer) chart.getXYPlot().getRenderer()).setBoxPaint(boxColors.get(0));
                }
                break;
            case "FastScatterPlot":
                chart = createChart(createFastScatterPlot(requireNonNull(xyDataset), conf), conf);
                break;
            case "WaferMapChart":
                chart = createChart(WaferMapFactory.createWaferMapPlot(requireNonNull(xyzDataset), conf), conf);
                if (conf.isGenerateLegend()) {
                    final LegendTitle waferLegend = new LegendTitle(chart.getPlot());
                    waferLegend.setPosition(RectangleEdge.BOTTOM);
                    chart.addSubtitle(waferLegend);
                }
                break;
            case "FlowChart":
                final FlowPlot flowPlot = new FlowPlot(flowDataset);
                chart = createChart(flowPlot, conf);
                final List<Color> nodeColors = getSeriesColors(conf);
                if (!nodeColors.isEmpty()) {
                    flowPlot.setNodeColorSwatch(nodeColors);
                }
                break;

            default:
                // not possible, the type has been verified when reading the data
                throw new IllegalStateException(chartType);

        }

        setCommonParameters(chart, conf);
        ChartStyle.applyToPlot(chart.getPlot(), conf);
        ChartStyle.applyToChart(chart, conf);

        return chart;
    }


    /**
     * Create a chart for a plot that ChartFactory does not support.
     */
    private static JFreeChart createChart(final Plot plot, final Configuration config) {
        final JFreeChart chart = new JFreeChart(config.getTitle(), JFreeChart.DEFAULT_TITLE_FONT, plot, false);
        // the same as for charts that are created by the ChartFactory
        chart.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(config.isOutlineVisible());
        plot.setOutlinePaint(config.getOutlineColor()); //null
        if (config.getForegroundAlpha() != null) {
            plot.setForegroundAlpha(config.getForegroundAlpha());
        }
        return chart;
    }

    /**
     * Create an axis that looks the same as another one.
     */
    private static NumberAxis createNumberAxis(final ValueAxis axis) {
        final NumberAxis numberAxis = new NumberAxis();
        copyAxisStyle(axis, numberAxis);
        return numberAxis;
    }

    static void copyAxisStyle(final ValueAxis axis, final ValueAxis numberAxis) {
        numberAxis.setLabel(axis.getLabel());
        numberAxis.setLabelFont(axis.getLabelFont());
        numberAxis.setLabelPaint(axis.getLabelPaint());
        numberAxis.setTickLabelFont(axis.getTickLabelFont());
        numberAxis.setTickLabelPaint(axis.getTickLabelPaint());
    }

    /**
     * Each of the bars is narrower than the previous one, that is behind it.
     */
    private static LayeredBarRenderer createLayeredBarRenderer(final int seriesCount) {
        final LayeredBarRenderer renderer = new LayeredBarRenderer();
        for (int i = 0; i < seriesCount; i++) {
            // JFreeChart makes the first bar 40% narrower and the last one 0%, correct this
            final double reduction = seriesCount == 1 ? 0 : 0.4 * (seriesCount - 1 - i) / (seriesCount - 1);
            renderer.setSeriesBarWidth(i, (1 - 0.8 * i / seriesCount) / (1 - reduction));
        }
        return renderer;
    }

    private static FastScatterPlot createFastScatterPlot(final XYDataset dataset, final Configuration config) {
        int count = 0;
        for (int series = 0; series < dataset.getSeriesCount(); series++) {
            count += dataset.getItemCount(series);
        }
        final float[][] data = new float[2][count];
        int index = 0;
        for (int series = 0; series < dataset.getSeriesCount(); series++) {
            for (int item = 0; item < dataset.getItemCount(series); item++) {
                data[0][index] = (float) dataset.getXValue(series, item);
                data[1][index] = (float) dataset.getYValue(series, item);
                index++;
            }
        }

        // only used for the style of the axes
        final XYPlot example = ChartFactory.createScatterPlot(null, config.getDomainAxisLabel(), config.getRangeAxisLabel(), null).getXYPlot();
        final NumberAxis domainAxis = createNumberAxis(example.getDomainAxis());
        domainAxis.setAutoRangeIncludesZero(config.isDomainAutoRangeIncludesZero());
        final NumberAxis rangeAxis = createNumberAxis(example.getRangeAxis());
        rangeAxis.setAutoRangeIncludesZero(config.isRangeAutoRangeIncludesZero());

        // this plot also draws a gridline for each of the minor ticks
        domainAxis.setMinorTickCount(1);
        rangeAxis.setMinorTickCount(1);

        final FastScatterPlot plot = new FastScatterPlot(data, domainAxis, rangeAxis);
        final List<Color> colors = getSeriesColors(config);
        plot.setPaint(colors.isEmpty() ? Color.RED : colors.get(0));
        plot.setDomainGridlinePaint(getGridlineColor(config));
        plot.setRangeGridlinePaint(getGridlineColor(config));
        plot.setDomainGridlinesVisible(config.isDomainGridlinesVisible());
        plot.setRangeGridlinesVisible(config.isRangeGridlinesVisible());
        return plot;
    }

    private static boolean hasVolume(final OHLCDataset dataset) {
        for (int i = 0; i < dataset.getItemCount(0); i++) {
            if (dataset.getVolumeValue(0, i) > 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Use the color of each line for the area around it.
     */
    private static void setDeviationColors(final JFreeChart chart) {
        final AbstractRenderer renderer = (AbstractRenderer) chart.getXYPlot().getRenderer();
        for (int i = 0; i < chart.getXYPlot().getSeriesCount(); i++) {
            renderer.setSeriesFillPaint(i, renderer.lookupSeriesPaint(i));
        }
    }

    private static void setPolarParameters(final JFreeChart chart, final Configuration config) {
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
        setSeriesColors(plot.getRenderer(), config.getSeriesColors());
    }

    private static void setCategoryChartParameters(final JFreeChart chart, final Configuration config) throws XPathException {
        setPlotAndNumberAxisParameters(chart, config);
        setCategoryRange(chart, config);
        setCategoryItemLabelGenerator(chart, config);
        setCategoryLabelPositions(chart, config);
        setSeriesColors(chart, config);
        setAxisColors(chart, config);
    }

    private static void setPlotAndNumberAxisParameters(final JFreeChart chart, final Configuration config) {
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
            setSeriesColors(chart, config);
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
    private static Color getGridlineColor(final Configuration config) {
        if (config.getGridlineColor() != null) {
            return config.getGridlineColor();
        }
        final Color background = config.getPlotBackgroundColor();
        return background == null || Color.WHITE.equals(background) ? Color.LIGHT_GRAY : Color.WHITE;
    }

    private static void setTimeSeriesParameters(final JFreeChart chart, final Configuration config) {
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

    private static void setTimeAxisParameters(final DateAxis timeAxis, final Configuration config) {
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
                final Class<?> generatorClass = Class.forName(className, false, JFreeChartFactory.class.getClassLoader());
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

    private static void setSeriesColors(final JFreeChart chart, final Configuration config) {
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
    static List<Color> getSeriesColors(final Configuration config) {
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

    private static void setSeriesColors(final Object renderer, final List<String> seriesColors) {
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

    static void setPieChartParameters(final JFreeChart chart, final Configuration config) {
        setPlotAndNumberAxisParameters(chart, config);
        setPieSectionLabel(chart, config);
        setSectionColors(chart, config);
    }

    private static void setPieSectionLabel(final JFreeChart chart, final Configuration config) {
        final String pieSectionLabel = config.getPieSectionLabel();
        final String pieSectionNumberFormat = config.getPieSectionNumberFormat();
        final String pieSectionPercentFormat = config.getPieSectionPercentFormat();
        if (pieSectionLabel != null) {
            if (chart.getPlot() instanceof MultiplePiePlot) {
                ((PiePlot<?>) ((MultiplePiePlot) chart.getPlot()).getPieChart().getPlot()).setLabelGenerator(new StandardPieSectionLabelGenerator(pieSectionLabel, new DecimalFormat(pieSectionNumberFormat), new DecimalFormat(pieSectionPercentFormat)));
            } else {
                ((PiePlot<?>) chart.getPlot()).setLabelGenerator(new StandardPieSectionLabelGenerator(pieSectionLabel, new DecimalFormat(pieSectionNumberFormat), new DecimalFormat(pieSectionPercentFormat)));
            }
        }
    }

    private static void setSectionColors(final JFreeChart chart, final Configuration config) {
        final List<String> sectionColors = config.getSectionColors();

        if (chart.getPlot() instanceof MultiplePiePlot) {
            if (!config.getSectionColorsByName().isEmpty()) {
                throw new IllegalArgumentException("The sectionColors of a MultiplePieChart must be a list of colors, without names.");
            }
            if (!sectionColors.isEmpty()) {
                chart.getPlot().setDrawingSupplier(new PiePlotDrawingSupplier(sectionColors));
            }

        } else {
            final PiePlot plot = (PiePlot) chart.getPlot();
            config.getSectionColorsByName().forEach((name, color) -> setSectionColor(plot, name, color));

            // a list has a name and a color for each section
            for (int i = 0; i < sectionColors.size(); i += 2) {
                setSectionColor(plot, sectionColors.get(i), i + 1 < sectionColors.size() ? sectionColors.get(i + 1) : "");
            }
        }
    }

    private static void setSectionColor(final PiePlot plot, final String sectionName, final String colorName) {
        try {
            plot.setSectionPaint(sectionName, Colour.getColor(colorName));
        } catch (final XPathException e) {
            LOGGER.warn(MessageFormat.format("Invalid colour name or hex value specified for "
                    + "SectionColors: {0}, default colour will be used instead. "
                    + "Section Name: {1}", colorName, sectionName));
        }
    }

    private static void setCommonParameters(final JFreeChart chart, final Configuration config) {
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
