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
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.SymbolAxis;
import org.jfree.chart.labels.CategoryItemLabelGenerator;
import org.jfree.chart.labels.StandardCategoryToolTipGenerator;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.MultiplePiePlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.SpiderWebPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.CategoryItemRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.xy.XYBarRenderer;
import org.jfree.chart.renderer.xy.XYDotRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.title.LegendTitle;
import org.jfree.chart.title.TextTitle;
import org.jfree.chart.ui.RectangleEdge;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.general.PieDataset;
import org.jfree.data.xy.IntervalXYDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYZDataset;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.awt.BasicStroke;
import java.awt.Color;
import java.lang.reflect.Constructor;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.StringTokenizer;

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
    static final String CHART_TYPES = "CategoryDataset: AreaChart BarChart LineChart " +
            "MultiplePieChart MultiplePieChart3D SpiderWebChart StackedAreaChart StackedBarChart WaterfallChart. " +
            "PieDataset: PieChart PieChart3D RingChart. " +
            "XYDataset: ScatterPlot XYAreaChart XYBarChart XYLineChart. " +
            "XYDataset with xs:dateTime or xs:date values for X: TimeSeriesChart. " +
            "XYZDataset: BubbleChart. " +
            "BarChart3D, LineChart3D and StackedBarChart3D are rendered as the chart without 3D.";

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

        // Currently four dataset types supported
        CategoryDataset categoryDataset = null;
        PieDataset pieDataset = null;
        XYDataset xyDataset = null;
        XYZDataset xyzDataset = null;

        switch (chartType) {
            case "PieChart":
            case "PieChart3D":
            case "RingChart":
                LOGGER.debug("Reading PieDataset");
                pieDataset = DatasetBuilder.readPieDataset(reader);
                break;
            case "ScatterPlot":
            case "XYAreaChart":
            case "XYBarChart":
            case "XYLineChart":
                LOGGER.debug("Reading XYDataset");
                xyDataset = DatasetBuilder.readXYDataset(reader);
                break;
            case "TimeSeriesChart":
                LOGGER.debug("Reading XYDataset with dates");
                xyDataset = DatasetBuilder.readTimeSeriesDataset(reader, conf.getTimeZone());
                break;
            case "BubbleChart":
                LOGGER.debug("Reading XYZDataset");
                xyzDataset = DatasetBuilder.readXYZDataset(reader);
                break;
            case "AreaChart":
            case "BarChart":
            case "BarChart3D":
            case "LineChart":
            case "LineChart3D":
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
                chart = ChartFactory.createXYBarChart(
                        conf.getTitle(), conf.getDomainAxisLabel(), false,
                        //conf.getRangeAxisLabel(), new XYBarDataset(XYDataset, conf.getBarWidth()),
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


            default:
                // not possible, the type has been verified when reading the data
                throw new IllegalStateException(chartType);

        }

        setCommonParameters(chart, conf);

        return chart;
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
        if (chart.getPlot() instanceof final CategoryPlot categoryPlot) {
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

            final NumberAxis rangeAxis = (NumberAxis) categoryPlot.getRangeAxis();
            rangeAxis.setAutoRangeIncludesZero(config.isRangeAutoRangeIncludesZero());
            if (config.isRangeIntegerTickUnits()) {
                rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
            }

        } else if (chart.getPlot() instanceof final XYPlot xyPlot) {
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

            if (xyPlot.getDomainAxis() instanceof final NumberAxis domainAxis) {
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

            if (xyPlot.getRangeAxis() instanceof final NumberAxis rangeAxis) {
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
        final Color background = config.getPlotBackgroundColor();
        return background == null || Color.WHITE.equals(background) ? Color.LIGHT_GRAY : Color.WHITE;
    }

    private static void setTimeSeriesParameters(final JFreeChart chart, final Configuration config) {
        final XYPlot plot = chart.getXYPlot();

        final DateAxis timeAxis = (DateAxis) plot.getDomainAxis();
        timeAxis.setTimeZone(config.getTimeZone());
        if (config.getDateFormat() != null) {
            final DateFormat dateFormat = new SimpleDateFormat(config.getDateFormat());
            dateFormat.setTimeZone(config.getTimeZone());
            timeAxis.setDateFormatOverride(dateFormat);
        }
        if (config.getDomainLowerMargin() != null) {
            timeAxis.setLowerMargin(config.getDomainLowerMargin());
        }
        if (config.getDomainUpperMargin() != null) {
            timeAxis.setUpperMargin(config.getDomainUpperMargin());
        }
        if (config.getTimeAxisColor() != null) {
            timeAxis.setLabelPaint(config.getTimeAxisColor());
        }
        if (config.getValueAxisColor() != null) {
            plot.getRangeAxis().setLabelPaint(config.getValueAxisColor());
        }

        setPlotAndNumberAxisParameters(chart, config);
    }

    private static void setRenderer(final JFreeChart chart, final Configuration config) {
        if (chart.getPlot() instanceof final CategoryPlot plot && config.isOnlyShape()) {
            final CategoryItemRenderer renderer = new LineAndShapeRenderer(false, true);
            plot.setDomainGridlinesVisible(true);
            plot.setRangeGridlinesVisible(true);
            plot.setRenderer(renderer);
        } else if (chart.getPlot() instanceof final XYPlot xyPlot) {
            if (config.getDotWidth() != 1 || config.getDotHeight() != 1) {
                final XYDotRenderer xyDotRenderer = new XYDotRenderer();
                if (config.getDotWidth() != 1) {
                    xyDotRenderer.setDotWidth(config.getDotWidth());
                }
                if (config.getDotHeight() != 1) {
                    xyDotRenderer.setDotHeight(config.getDotHeight());
                }
                xyPlot.setRenderer(xyDotRenderer);
            } else if (xyPlot.getRenderer() instanceof final XYBarRenderer xyPlotRenderer) {
                if (config.isUseYInterval()) {
                    xyPlotRenderer.setUseYInterval(true);
                    xyPlot.setRenderer(xyPlotRenderer);
                }

            }

            if (config.getLineWidth() != null) {
                final int seriesCount = xyPlot.getDataset().getSeriesCount();
                for (int i = 0; i < seriesCount; i++) {
                    xyPlot.getRenderer().setSeriesStroke(i, new BasicStroke(config.getLineWidth(), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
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
                final Class<?> generatorClass = Class.forName(className);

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
        final String seriesColors = config.getSeriesColors();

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

    private static void setSeriesColors(final Object renderer, final String seriesColors) {
        if (seriesColors != null) {
            final StringTokenizer st = new StringTokenizer(seriesColors, ",");

            int i = 0;
            while (st.hasMoreTokens()) {
                final String colorName = st.nextToken().trim();

                try {
                    final Color color = Colour.getColor(colorName);

                    if (renderer instanceof SpiderWebPlot) {
                        ((SpiderWebPlot) renderer).setSeriesPaint(i, color);
                    } else if (renderer instanceof XYItemRenderer) {
                        ((XYItemRenderer) renderer).setSeriesPaint(i, color);
                    } else {
                        ((CategoryItemRenderer) renderer).setSeriesPaint(i, color);
                    }

                } catch (final XPathException e) {
                    LOGGER.warn("Invalid colour name or hex value specified for SeriesColors: " + colorName + ", default colour will be used instead.");
                }

                i++;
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

        if (valueAxisColor != null) {
            if (chart.getPlot() instanceof SpiderWebPlot) {
                //((SpiderWebPlot) chart.getPlot()).setAxisLinePaint(valueAxisColor);
            } else {
                ((CategoryPlot) chart.getPlot()).getRangeAxis().setLabelPaint(valueAxisColor);
            }
        }
    }

    private static void setPieChartParameters(final JFreeChart chart, final Configuration config) {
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
        final String sectionColors = config.getSectionColors();
        final String sectionColorsDelimiter = config.getSectionColorsDelimiter();

        if (sectionColors != null) {
            if (chart.getPlot() instanceof MultiplePiePlot) {
                chart.getPlot().setDrawingSupplier(new PiePlotDrawingSupplier(sectionColors));

            } else {
                final PiePlot plot = (PiePlot) chart.getPlot();

                final StringTokenizer st = new StringTokenizer(sectionColors, sectionColorsDelimiter);
                while (st.hasMoreTokens()) {
                    final String sectionName = st.nextToken().trim();
                    String colorName = "";

                    if (st.hasMoreTokens()) {
                        colorName = st.nextToken().trim();
                    }

                    try {
                        final Color color = Colour.getColor(colorName);
                        plot.setSectionPaint(sectionName, color);
                    } catch (final XPathException e) {
                        LOGGER.warn(MessageFormat.format("Invalid colour name or hex value specified for "
                                + "SectionColors: {0}, default colour will be used instead. "
                                + "Section Name: {1}", colorName, sectionName));
                    }

                }
            }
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
