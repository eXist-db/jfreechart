/*
 * SPDX-FileCopyrightText: 2009-2015 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.exist.xquery.XPathException;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.ui.RectangleEdge;
import org.jfree.chart.util.TableOrder;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Stroke;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.TimeZone;

/**
 * Class for storing all configuration items for charts, except chart type.
 *
 * @author Dannes Wessels (dizzzz@exist-db.org)
 * @author Andrzej Taramina (andrzej@chaeron.com)
 * @author Leif-Jöran Olsson (ljo@exist-db.org)
 */
public class Configuration {

    // Image type
    public static final String DEFAULT_IMAGE_TYPE = "svgz";

    // Limits, so that a configuration cannot use all memory of the server
    private static final int MAX_IMAGE_SIZE = 10_000;
    private static final int MAX_PIXELS = 25_000_000;
    // Default dimension of image
    private int imageHeight = 300;
    private int imageWidth = 400;
    // for XYDotRenderer
    private int dotHeight = 1;
    private int dotWidth = 1;
    // for XYBarRenderer
    private Double barWidth;
    // for CyclicXYLineChart
    private Double domainCyclePeriod;
    // for combined charts
    private final List<Chart> charts = new ArrayList<>();
    // for Histogram
    private int histogramBins = 10;
    // Chart title
    private String title;
    private String imageType = DEFAULT_IMAGE_TYPE;

    // Labels
    private String categoryAxisLabel;
    private String domainAxisLabel;
    private String rangeAxisLabel;
    private String timeAxisLabel;
    private String valueAxisLabel;
    private String pieSectionLabel;
    private String pieSectionNumberFormat = "0";
    private String pieSectionPercentFormat = "0.0%";

    private String categoryItemLabelGeneratorClass;
    private String categoryItemLabelGeneratorParameter = "{2}";
    private String categoryItemLabelGeneratorNumberFormat = "0";
    private CategoryLabelPositions categoryLabelPositions = CategoryLabelPositions.STANDARD;

    // Time axis; not the time zone of the server, to get the same chart on each server
    private TimeZone timeZone = TimeZone.getTimeZone("UTC");
    private String dateFormat;

    // Orientation and Order
    private TableOrder order = TableOrder.BY_COLUMN;
    private PlotOrientation orientation = PlotOrientation.HORIZONTAL;

    // Colors
    private Color titleColor;
    private Color chartBackgroundColor;
    private Color plotBackgroundColor = Color.white;

    private Color categoryAxisColor;
    private Color timeAxisColor;
    private Color valueAxisColor;

    private Color outlineColor = Color.gray;
    private Color pieShadowColor = new Color(151, 151, 151, 128);

    private List<String> seriesColors = Collections.emptyList();

    private List<String> sectionColors = Collections.emptyList();
    private final Map<String, String> sectionColorsByName = new LinkedHashMap<>();

    // Range
    private Double rangeLowerBound;
    private Double rangeUpperBound;
    private Double rangeLowerMargin;
    private Double rangeUpperMargin;

    // Domain
    private Double domainLowerBound;
    private Double domainUpperBound;
    private Double domainLowerMargin;
    private Double domainUpperMargin;

    // Alpha
    private Float foregroundAlpha;

    // Misc flags
    private boolean generateLegend = false;
    private boolean generateTooltips = false;
    private boolean generateUrls = false;

    private boolean onlyShape = false;

    private boolean rangeAutoRangeIncludesZero = true;
    private boolean domainAutoRangeIncludesZero = true;
    private boolean rangeZeroBaselineVisible = true;
    private boolean domainZeroBaselineVisible = true;
    private boolean rangeIntegerTickUnits = false;
    private boolean domainIntegerTickUnits = false;
    private boolean rangeGridlinesVisible = false;
    private boolean domainGridlinesVisible = false;
    private boolean rangeGridbandsVisible = false;
    private boolean domainGridbandsVisible = false;

    private boolean outlineVisible = true;
    private boolean pieSectionOutlinesVisible = true;

    // for XYBarRenderer
    private boolean useYInterval = false;
    private boolean useDomainSymbolAxis = false;
    private boolean useDomainNumberAxis = false;
    private boolean useRangeSymbolAxis = false;
    private Float lineWidth;

    // Texts
    private String subtitle;
    private String fontFamily;
    private Float titleFontSize;
    private Float labelFontSize;
    private Float tickLabelFontSize;
    private Float legendFontSize;
    private Float itemLabelFontSize;
    private Color textColor;

    // Chart
    private RectangleEdge legendPosition;
    private Integer padding;
    private Boolean borderVisible;
    private Color borderColor;
    private Color gridlineColor;

    // Axes; null is the default of JFreeChart
    private Color domainAxisColor;
    private Color rangeAxisColor;
    private Boolean domainAxisVisible;
    private Boolean rangeAxisVisible;
    private Boolean domainInverted;
    private Boolean rangeInverted;
    private Boolean domainLogarithmic;
    private Boolean rangeLogarithmic;
    private Double domainTickUnit;
    private Double rangeTickUnit;
    private String domainNumberFormat;
    private String rangeNumberFormat;
    private Boolean domainVerticalTickLabels;
    private String timeLowerBound;
    private String timeUpperBound;

    // Lines, shapes, labels and bars
    private Boolean linesVisible;
    private Boolean shapesVisible;
    private Boolean itemLabelsVisible;
    private String itemLabelFormat = "{2}";
    private String itemLabelNumberFormat = "0.##";
    private Double barMargin;
    private Double categoryMargin;
    private Double maximumBarWidth;
    private Boolean barOutlinesVisible;
    private Boolean stackedAsPercentages;

    // Pies
    private Double pieStartAngle;
    private Boolean pieLabelsVisible;
    private Double ringSectionDepth;
    private final Map<String, Double> pieExplodedSections = new LinkedHashMap<>();

    // Styles of the lines of the series
    private final List<LineStyle> lineStyles = new ArrayList<>();

    // Lines and areas for special values
    private final List<Marker> domainMarkers = new ArrayList<>();
    private final List<Marker> rangeMarkers = new ArrayList<>();

    // =========================
    // Getters
    public String getSubtitle() {
        return subtitle;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public Float getTitleFontSize() {
        return titleFontSize;
    }

    public Float getLabelFontSize() {
        return labelFontSize;
    }

    public Float getTickLabelFontSize() {
        return tickLabelFontSize;
    }

    public Float getLegendFontSize() {
        return legendFontSize;
    }

    public Float getItemLabelFontSize() {
        return itemLabelFontSize;
    }

    public Color getTextColor() {
        return textColor;
    }

    public RectangleEdge getLegendPosition() {
        return legendPosition;
    }

    public Integer getPadding() {
        return padding;
    }

    public Boolean getBorderVisible() {
        return borderVisible;
    }

    public Color getBorderColor() {
        return borderColor;
    }

    public Color getGridlineColor() {
        return gridlineColor;
    }

    public Color getDomainAxisColor() {
        return domainAxisColor;
    }

    public Color getRangeAxisColor() {
        return rangeAxisColor;
    }

    public Boolean getDomainAxisVisible() {
        return domainAxisVisible;
    }

    public Boolean getRangeAxisVisible() {
        return rangeAxisVisible;
    }

    public Boolean getDomainInverted() {
        return domainInverted;
    }

    public Boolean getRangeInverted() {
        return rangeInverted;
    }

    public Boolean getDomainLogarithmic() {
        return domainLogarithmic;
    }

    public Boolean getRangeLogarithmic() {
        return rangeLogarithmic;
    }

    public Double getDomainTickUnit() {
        return domainTickUnit;
    }

    public Double getRangeTickUnit() {
        return rangeTickUnit;
    }

    public String getDomainNumberFormat() {
        return domainNumberFormat;
    }

    public String getRangeNumberFormat() {
        return rangeNumberFormat;
    }

    public Boolean getDomainVerticalTickLabels() {
        return domainVerticalTickLabels;
    }

    public String getTimeLowerBound() {
        return timeLowerBound;
    }

    public String getTimeUpperBound() {
        return timeUpperBound;
    }

    public Boolean getLinesVisible() {
        return linesVisible;
    }

    public Boolean getShapesVisible() {
        return shapesVisible;
    }

    public Boolean getItemLabelsVisible() {
        return itemLabelsVisible;
    }

    public String getItemLabelFormat() {
        return itemLabelFormat;
    }

    public String getItemLabelNumberFormat() {
        return itemLabelNumberFormat;
    }

    public Double getBarMargin() {
        return barMargin;
    }

    public Double getCategoryMargin() {
        return categoryMargin;
    }

    public Double getMaximumBarWidth() {
        return maximumBarWidth;
    }

    public Boolean getBarOutlinesVisible() {
        return barOutlinesVisible;
    }

    public Boolean getStackedAsPercentages() {
        return stackedAsPercentages;
    }

    public Double getPieStartAngle() {
        return pieStartAngle;
    }

    public Boolean getPieLabelsVisible() {
        return pieLabelsVisible;
    }

    public Double getRingSectionDepth() {
        return ringSectionDepth;
    }

    public Map<String, Double> getPieExplodedSections() {
        return pieExplodedSections;
    }

    public List<LineStyle> getLineStyles() {
        return lineStyles;
    }

    public List<Marker> getDomainMarkers() {
        return domainMarkers;
    }

    public List<Marker> getRangeMarkers() {
        return rangeMarkers;
    }

    public String getImageType() {
        return imageType;
    }

    public String getTimeAxisLabel() {
        return timeAxisLabel;
    }

    public Color getTimeAxisColor() {
        return timeAxisColor;
    }

    public String getCategoryAxisLabel() {
        return categoryAxisLabel;
    }

    public Color getCategoryAxisColor() {
        return categoryAxisColor;
    }

    public boolean isGenerateLegend() {
        return generateLegend;
    }

    public boolean isGenerateTooltips() {
        return generateTooltips;
    }

    public boolean isGenerateUrls() {
        return generateUrls;
    }

    public boolean isOnlyShape() {
        return onlyShape;
    }

    public boolean isRangeAutoRangeIncludesZero() {
        return rangeAutoRangeIncludesZero;
    }

    public boolean isDomainAutoRangeIncludesZero() {
        return domainAutoRangeIncludesZero;
    }

    public boolean isRangeZeroBaselineVisible() {
        return rangeZeroBaselineVisible;
    }

    public boolean isDomainZeroBaselineVisible() {
        return domainZeroBaselineVisible;
    }

    public boolean isRangeIntegerTickUnits() {
        return rangeIntegerTickUnits;
    }

    public boolean isDomainIntegerTickUnits() {
        return domainIntegerTickUnits;
    }

    public boolean isRangeGridlinesVisible() {
        return rangeGridlinesVisible;
    }

    public boolean isDomainGridlinesVisible() {
        return domainGridlinesVisible;
    }

    public boolean isRangeGridbandsVisible() {
        return rangeGridbandsVisible;
    }

    public boolean isDomainGridbandsVisible() {
        return domainGridbandsVisible;
    }

    public boolean isOutlineVisible() {
        return outlineVisible;
    }

    public boolean isPieSectionOutlinesVisible() {
        return pieSectionOutlinesVisible;
    }

    public boolean isUseYInterval() {
        return useYInterval;
    }

    public boolean isUseDomainSymbolAxis() {
        return useDomainSymbolAxis;
    }

    public boolean isUseDomainNumberAxis() {
        return useDomainNumberAxis;
    }

    public boolean isUseRangeSymbolAxis() {
        return useRangeSymbolAxis;
    }

    public PlotOrientation getOrientation() {
        return orientation;
    }

    public TableOrder getOrder() {
        return order;
    }

    public String getTitle() {
        return title;
    }

    public String getValueAxisLabel() {
        return valueAxisLabel;
    }

    public Color getValueAxisColor() {
        return valueAxisColor;
    }

    public int getImageHeight() {
        return imageHeight;
    }

    public int getImageWidth() {
        return imageWidth;
    }

    public int getDotHeight() {
        return dotHeight;
    }

    public int getDotWidth() {
        return dotWidth;
    }

    public Double getBarWidth() {
        return barWidth;
    }

    /**
     * One of the charts of a combined chart.
     *
     * @param weight          Size, compared to the other charts
     * @param sharedRangeAxis Use the range axis of the first chart
     */
    public static final class Chart {
        private final String type;
        private final int weight;
        private final boolean sharedRangeAxis;
        private final Configuration configuration;

        Chart(final String type, final int weight, final boolean sharedRangeAxis, final Configuration configuration) {
            this.type = type;
            this.weight = weight;
            this.sharedRangeAxis = sharedRangeAxis;
            this.configuration = configuration;
        }

        public String type() {
            return type;
        }

        public int weight() {
            return weight;
        }

        public boolean sharedRangeAxis() {
            return sharedRangeAxis;
        }

        public Configuration configuration() {
            return configuration;
        }
    }

    public List<Chart> getCharts() {
        return charts;
    }

    public Double getDomainCyclePeriod() {
        return domainCyclePeriod;
    }

    public int getHistogramBins() {
        return histogramBins;
    }

    public TimeZone getTimeZone() {
        return timeZone;
    }

    /**
     * Get the pattern for the dates on the time axis, NULL when the format depends on the range of the axis.
     */
    public String getDateFormat() {
        return dateFormat;
    }

    public String getDomainAxisLabel() {
        return domainAxisLabel;
    }

    public String getRangeAxisLabel() {
        return rangeAxisLabel;
    }

    public String getPieSectionLabel() {
        return pieSectionLabel;
    }

    public String getPieSectionNumberFormat() {
        return pieSectionNumberFormat;
    }

    public String getPieSectionPercentFormat() {
        return pieSectionPercentFormat;
    }

    public Color getTitleColor() {
        return titleColor;
    }

    public Color getChartBackgroundColor() {
        return chartBackgroundColor;
    }

    public Color getPlotBackgroundColor() {
        return plotBackgroundColor;
    }

    public Color getOutlineColor() {
        return outlineColor;
    }

    public Color getPieShadowColor() {
        return pieShadowColor;
    }

    public Double getRangeLowerBound() {
        return rangeLowerBound;
    }

    public Double getRangeUpperBound() {
        return rangeUpperBound;
    }

    public Double getRangeLowerMargin() {
        return rangeLowerMargin;
    }

    public Double getRangeUpperMargin() {
        return rangeUpperMargin;
    }

    public Double getDomainLowerBound() {
        return domainLowerBound;
    }

    public Double getDomainUpperBound() {
        return domainUpperBound;
    }

    public Double getDomainLowerMargin() {
        return domainLowerMargin;
    }

    public Double getDomainUpperMargin() {
        return domainUpperMargin;
    }

    public Float getForegroundAlpha() {
        return foregroundAlpha;
    }

    public Float getLineWidth() {
        return lineWidth;
    }

    public String getCategoryItemLabelGeneratorClass() {
        return categoryItemLabelGeneratorClass;
    }

    public String getCategoryItemLabelGeneratorParameter() {
        return categoryItemLabelGeneratorParameter;
    }

    public String getCategoryItemLabelGeneratorNumberFormat() {
        return categoryItemLabelGeneratorNumberFormat;
    }

    public CategoryLabelPositions getCategoryLabelPositions() {
        return categoryLabelPositions;
    }

    public List<String> getSeriesColors() {
        return seriesColors;
    }

    public List<String> getSectionColors() {
        return sectionColors;
    }

    public Map<String, String> getSectionColorsByName() {
        return sectionColorsByName;
    }

    /**
     * Read all options.
     *
     * @param options Options by name. A value is a text, number, boolean, map (of a chart, or with colors) or a
     *                collection of these. An empty collection or text is the same as an option that is not present.
     * @throws XPathException An option is unknown, or has a wrong value.
     */
    public void parse(final Map<String, ?> options) throws XPathException {
        for (final Map.Entry<String, ?> option : options.entrySet()) {
            final String name = option.getKey();
            final List<?> values = option.getValue() instanceof Collection<?>
                    ? new ArrayList<>((Collection<?>) option.getValue())
                    : Collections.singletonList(option.getValue());

            switch (name) {
                case "charts":
                    for (final Object chart : values) {
                        parseChart(chart);
                    }
                    break;

                case "domainMarkers":
                    addMarkers(domainMarkers, name, values);
                    break;

                case "rangeMarkers":
                    addMarkers(rangeMarkers, name, values);
                    break;

                case "lineStyles":
                    for (final String style : parseList(name, values, ",")) {
                        lineStyles.add(parseLineStyle(name, style));
                    }
                    break;

                case "pieExplodedSections":
                    for (final Object value : values) {
                        if (!(value instanceof Map<?, ?>)) {
                            throw new XPathException(MessageFormat.format("\"{0}\" must be a map", name));
                        }
                        for (final Map.Entry<?, ?> section : ((Map<?, ?>) value).entrySet()) {
                            pieExplodedSections.put(String.valueOf(section.getKey()),
                                    parseInRange(name, getSingleValue(name, section.getValue()), 0, 1));
                        }
                    }
                    break;

                case "seriesColors":
                    seriesColors = parseList(name, values, ",");
                    break;

                case "sectionColors":
                    if (values.size() == 1 && values.get(0) instanceof Map<?, ?>) {
                        final Map<?, ?> colors = (Map<?, ?>) values.get(0);
                        for (final Map.Entry<?, ?> color : colors.entrySet()) {
                            sectionColorsByName.put(String.valueOf(color.getKey()), getSingleValue(name, color.getValue()));
                        }
                    } else {
                        final Object delimiter = options.get("sectionColorsDelimiter");
                        sectionColors = parseList(name, values, delimiter == null ? "," : getSingleValue("sectionColorsDelimiter", delimiter));
                    }
                    break;

                case "sectionColorsDelimiter":
                    // see sectionColors
                    break;

                default:
                    final String value = values.isEmpty() ? "" : getSingleValue(name, values);
                    if (!value.isEmpty()) {
                        parseOption(name, value);
                    }
            }
        }

        // the memory that is needed for PNG and JPG depends on the number of pixels
        if (!imageType.toLowerCase(Locale.ROOT).startsWith("svg") && (long) imageWidth * imageHeight > MAX_PIXELS) {
            throw new XPathException(MessageFormat.format("The image is too large, the maximum is {0,number,0} pixels", MAX_PIXELS));
        }
    }

    /**
     * Read the configuration of one of the charts of a combined chart.
     */
    private void parseChart(final Object value) throws XPathException {
        if (!(value instanceof Map<?, ?>)) {
            throw new XPathException("Each of the \"charts\" must be a map");
        }

        String type = "";
        int weight = 1;
        boolean sharedRangeAxis = false;
        final Map<String, Object> options = new LinkedHashMap<>();
        for (final Map.Entry<?, ?> option : ((Map<?, ?>) value).entrySet()) {
            final String name = String.valueOf(option.getKey());
            if (isEmpty(option.getValue())) {
                continue;
            }
            switch (name) {
                case "type":
                    type = getSingleValue(name, option.getValue());
                    break;
                case "weight":
                    weight = parseIntegerInRange(name, getSingleValue(name, option.getValue()), 1, 1000);
                    break;
                case "sharedRangeAxis":
                    sharedRangeAxis = parseBoolean(name, getSingleValue(name, option.getValue()));
                    break;
                default:
                    options.put(name, option.getValue());
            }
        }
        if (type.isEmpty()) {
            throw new XPathException("The \"type\" is missing for one of the \"charts\"");
        }

        final Configuration configuration = new Configuration();
        configuration.parse(options);
        charts.add(new Chart(type, weight, sharedRangeAxis, configuration));
    }

    /**
     * Read markers: a line for a value, or an area when there are two values.
     */
    private static void addMarkers(final List<Marker> markers, final String name, final List<?> values) throws XPathException {
        for (final Object value : values) {
            if (!(value instanceof Map<?, ?>)) {
                // only a value
                markers.add(new Marker(getSingleValue(name, value), null, null, null));
                continue;
            }
            final Map<?, ?> options = (Map<?, ?>) value;

            String from = null;
            String to = null;
            String label = null;
            Color color = null;
            for (final Map.Entry<?, ?> option : options.entrySet()) {
                final String key = String.valueOf(option.getKey());
                final String text = getSingleValue(name, option.getValue());
                if (text.isEmpty()) {
                    continue;
                }
                switch (key) {
                    case "value":
                    case "from":
                        if (from != null) {
                            throw new XPathException(MessageFormat.format("\"{0}\" cannot have a \"value\" and a \"from\"", name));
                        }
                        from = text;
                        break;
                    case "to":
                        to = text;
                        break;
                    case "label":
                        label = text;
                        break;
                    case "color":
                        color = Colour.getColor(text);
                        break;
                    default:
                        throw new XPathException(MessageFormat.format("Unexpected key \"{0}\" in \"{1}\"", key, name));
                }
            }
            if (from == null || (to == null) == options.containsKey("from")) {
                throw new XPathException(MessageFormat.format("Each of the \"{0}\" needs a \"value\", or a \"from\" and a \"to\"", name));
            }
            markers.add(new Marker(from, to, label, color));
        }
    }

    /**
     * Get a list of texts, a single text can have multiple values that are separated by a delimiter.
     */
    private static List<String> parseList(final String name, final List<?> values, final String delimiter) throws XPathException {
        final List<String> result = new ArrayList<>();
        if (values.size() == 1) {
            final StringTokenizer tokenizer = new StringTokenizer(getSingleValue(name, values), delimiter);
            while (tokenizer.hasMoreTokens()) {
                result.add(tokenizer.nextToken().trim());
            }
        } else {
            for (final Object value : values) {
                result.add(getSingleValue(name, value).trim());
            }
        }
        return result;
    }

    private static boolean isEmpty(final Object value) {
        return value instanceof Collection<?> && ((Collection<?>) value).isEmpty();
    }

    /**
     * Get the text of an option that has one value.
     */
    private static String getSingleValue(final String name, final Object value) throws XPathException {
        if (isEmpty(value)) {
            return "";
        }
        final Object single = value instanceof Collection<?> && ((Collection<?>) value).size() == 1
                ? ((Collection<?>) value).iterator().next() : value;
        if (single instanceof Collection || single instanceof Map) {
            throw new XPathException(MessageFormat.format("\"{0}\" must have a single value", name));
        }
        return String.valueOf(single);
    }

    private void parseOption(final String localName, final String value) throws XPathException {
        switch (localName) {
            case "title":
                title = value;
                break;
            case "categoryAxisLabel":
                categoryAxisLabel = value;
                break;
            case "categoryAxisColor":
                categoryAxisColor = Colour.getColor(value);
                break;
            case "valueAxisLabel":
                valueAxisLabel = value;
                break;
            case "valueAxisColor":
                valueAxisColor = Colour.getColor(value);
                break;
            case "timeAxisLabel":
                timeAxisLabel = value;
                break;
            case "timeAxisColor":
                timeAxisColor = Colour.getColor(value);
                break;
            case "domainCyclePeriod":
                domainCyclePeriod = parseDouble(localName, value);
                if (!(domainCyclePeriod > 0)) {
                    throw new XPathException(MessageFormat.format("Wrong value for \"{0}\"", localName));
                }
                break;
            case "histogramBins":
                histogramBins = parseIntegerInRange(localName, value, 1, 10_000);
                break;
            case "timeZone":
                try {
                    timeZone = TimeZone.getTimeZone(ZoneId.of(value));
                } catch (final DateTimeException ex) {
                    throw new XPathException(MessageFormat.format("Wrong value for \"{0}\": {1}", localName, ex.getMessage()));
                }
                break;
            case "dateFormat":
                try {
                    new SimpleDateFormat(value);
                } catch (final IllegalArgumentException ex) {
                    throw new XPathException(MessageFormat.format("Wrong value for \"{0}\": {1}", localName, ex.getMessage()));
                }
                dateFormat = value;
                break;
            case "domainAxisLabel":
                domainAxisLabel = value;
                break;
            case "rangeAxisLabel":
                rangeAxisLabel = value;
                break;
            case "pieSectionLabel":
                pieSectionLabel = parseLabelFormat(localName, value);
                break;
            case "pieSectionNumberFormat":
                pieSectionNumberFormat = parseFormat(localName, value);
                break;
            case "pieSectionPercentFormat":
                pieSectionPercentFormat = parseFormat(localName, value);
                break;
            case "orientation":
                if ("HORIZONTAL".equalsIgnoreCase(value)) {
                    orientation = PlotOrientation.HORIZONTAL;

                } else if ("VERTICAL".equalsIgnoreCase(value)) {
                    orientation = PlotOrientation.VERTICAL;

                } else {
                    throw new XPathException(MessageFormat.format("Wrong value for \"{0}\"", localName));
                }
                break;
            case "tableOrder":
                if ("COLUMN".equalsIgnoreCase(value)) {
                    order = TableOrder.BY_COLUMN;

                } else if ("ROW".equalsIgnoreCase(value)) {
                    order = TableOrder.BY_ROW;

                } else {
                    throw new XPathException(MessageFormat.format("Wrong value for \"{0}\"", localName));
                }
                break;

            case "legend":
                generateLegend = parseBoolean(localName, value);
                break;

            case "tooltips":
                generateTooltips = parseBoolean(localName, value);
                break;

            case "urls":
                generateUrls = parseBoolean(localName, value);
                break;

            case "onlyShape":
                onlyShape = parseBoolean(localName, value);
                break;

            case "rangeAutoRangeIncludesZero":
                rangeAutoRangeIncludesZero = parseBoolean(localName, value);
                break;

            case "domainAutoRangeIncludesZero":
                domainAutoRangeIncludesZero = parseBoolean(localName, value);
                break;

            case "rangeIntegerTickUnits":
                rangeIntegerTickUnits = parseBoolean(localName, value);
                break;

            case "domainIntegerTickUnits":
                domainIntegerTickUnits = parseBoolean(localName, value);
                break;

            case "rangeGridlinesVisible":
                rangeGridlinesVisible = parseBoolean(localName, value);
                break;

            case "domainGridlinesVisible":
                domainGridlinesVisible = parseBoolean(localName, value);
                break;

            case "rangeGridbandsVisible":
                rangeGridbandsVisible = parseBoolean(localName, value);
                break;

            case "domainGridbandsVisible":
                domainGridbandsVisible = parseBoolean(localName, value);
                break;

            case "rangeZeroBaselineVisible":
                rangeZeroBaselineVisible = parseBoolean(localName, value);
                break;

            case "domainZeroBaselineVisible":
                domainZeroBaselineVisible = parseBoolean(localName, value);
                break;

            case "outlineVisible":
                outlineVisible = parseBoolean(localName, value);
                break;

            case "pieSectionOutlinesVisible":
                pieSectionOutlinesVisible = parseBoolean(localName, value);
                break;

            case "useYInterval":
                useYInterval = parseBoolean(localName, value);
                break;

            case "useDomainSymbolAxis":
                useDomainSymbolAxis = parseBoolean(localName, value);
                break;

            case "useDomainNumberAxis":
                useDomainNumberAxis = parseBoolean(localName, value);
                break;

            case "useRangeSymbolAxis":
                useRangeSymbolAxis = parseBoolean(localName, value);
                break;

            case "width":
                imageWidth = parseIntegerInRange(localName, value, 1, MAX_IMAGE_SIZE);
                break;

            case "height":
                imageHeight = parseIntegerInRange(localName, value, 1, MAX_IMAGE_SIZE);
                break;

            case "dotWidth":
                dotWidth = parseIntegerInRange(localName, value, 1, 1000);
                break;

            case "dotHeight":
                dotHeight = parseIntegerInRange(localName, value, 1, 1000);
                break;

            case "barWidth":
                barWidth = parseInRange(localName, value, 0.01, 1);
                break;

            case "titleColor":
                titleColor = Colour.getColor(value);
                break;

            case "chartBackgroundColor":
                chartBackgroundColor = Colour.getColor(value);
                break;

            case "plotBackgroundColor":
                plotBackgroundColor = Colour.getColor(value);
                break;

            case "outlineColor":
                outlineColor = Colour.getColor(value);
                break;

            case "pieShadowColor":
                pieShadowColor = Colour.getColor(value);
                break;

            case "rangeLowerBound":
                rangeLowerBound = parseDouble(localName, value);
                break;

            case "rangeUpperBound":
                rangeUpperBound = parseDouble(localName, value);
                break;

            case "rangeLowerMargin":
                rangeLowerMargin = parseDouble(localName, value);
                break;

            case "rangeUpperMargin":
                rangeUpperMargin = parseDouble(localName, value);
                break;

            case "domainLowerBound":
                domainLowerBound = parseDouble(localName, value);
                break;

            case "domainUpperBound":
                domainUpperBound = parseDouble(localName, value);
                break;

            case "domainLowerMargin":
                domainLowerMargin = parseDouble(localName, value);
                break;

            case "domainUpperMargin":
                domainUpperMargin = parseDouble(localName, value);
                break;

            case "foregroundAlpha":
                foregroundAlpha = (float) parseInRange(localName, value, 0, 1);
                break;

            case "lineWidth":
                lineWidth = (float) parseInRange(localName, value, 0, 1000);
                break;

            case "categoryItemLabelGeneratorClass":
                categoryItemLabelGeneratorClass = value;
                break;

            case "categoryItemLabelGeneratorParameter":
                categoryItemLabelGeneratorParameter = parseLabelFormat(localName, value);
                break;
            case "categoryItemLabelGeneratorNumberFormat":
                categoryItemLabelGeneratorNumberFormat = parseFormat(localName, value);
                break;

            case "categoryLabelPositions":
                if ("UP_45".equalsIgnoreCase(value)) {
                    categoryLabelPositions = CategoryLabelPositions.UP_45;
                } else if ("UP_90".equalsIgnoreCase(value)) {
                    categoryLabelPositions = CategoryLabelPositions.UP_90;
                } else if ("DOWN_45".equalsIgnoreCase(value)) {
                    categoryLabelPositions = CategoryLabelPositions.DOWN_45;

                } else if ("DOWN_90".equalsIgnoreCase(value)) {
                    categoryLabelPositions = CategoryLabelPositions.DOWN_90;

                } else {
                    throw new XPathException(MessageFormat.format("Wrong value for \"{0}\"", localName));
                }
                break;

            case "imageType":
                imageType = value;
                break;

            case "subtitle":
                subtitle = value;
                break;

            case "fontFamily":
                fontFamily = value;
                break;

            case "titleFontSize":
                titleFontSize = (float) parseInRange(localName, value, 1, 200);
                break;

            case "labelFontSize":
                labelFontSize = (float) parseInRange(localName, value, 1, 200);
                break;

            case "tickLabelFontSize":
                tickLabelFontSize = (float) parseInRange(localName, value, 1, 200);
                break;

            case "legendFontSize":
                legendFontSize = (float) parseInRange(localName, value, 1, 200);
                break;

            case "itemLabelFontSize":
                itemLabelFontSize = (float) parseInRange(localName, value, 1, 200);
                break;

            case "textColor":
                textColor = Colour.getColor(value);
                break;

            case "legendPosition":
                legendPosition = parsePosition(localName, value);
                break;

            case "padding":
                padding = parseIntegerInRange(localName, value, 0, 1000);
                break;

            case "borderVisible":
                borderVisible = parseBoolean(localName, value);
                break;

            case "borderColor":
                borderColor = Colour.getColor(value);
                break;

            case "gridlineColor":
                gridlineColor = Colour.getColor(value);
                break;

            case "domainAxisColor":
                domainAxisColor = Colour.getColor(value);
                break;

            case "rangeAxisColor":
                rangeAxisColor = Colour.getColor(value);
                break;

            case "domainAxisVisible":
                domainAxisVisible = parseBoolean(localName, value);
                break;

            case "rangeAxisVisible":
                rangeAxisVisible = parseBoolean(localName, value);
                break;

            case "domainInverted":
                domainInverted = parseBoolean(localName, value);
                break;

            case "rangeInverted":
                rangeInverted = parseBoolean(localName, value);
                break;

            case "domainLogarithmic":
                domainLogarithmic = parseBoolean(localName, value);
                break;

            case "rangeLogarithmic":
                rangeLogarithmic = parseBoolean(localName, value);
                break;

            case "domainTickUnit":
                domainTickUnit = parseInRange(localName, value, Double.MIN_VALUE, Double.MAX_VALUE);
                break;

            case "rangeTickUnit":
                rangeTickUnit = parseInRange(localName, value, Double.MIN_VALUE, Double.MAX_VALUE);
                break;

            case "domainNumberFormat":
                domainNumberFormat = parseFormat(localName, value);
                break;

            case "rangeNumberFormat":
                rangeNumberFormat = parseFormat(localName, value);
                break;

            case "domainVerticalTickLabels":
                domainVerticalTickLabels = parseBoolean(localName, value);
                break;

            case "timeLowerBound":
                timeLowerBound = value;
                break;

            case "timeUpperBound":
                timeUpperBound = value;
                break;

            case "linesVisible":
                linesVisible = parseBoolean(localName, value);
                break;

            case "shapesVisible":
                shapesVisible = parseBoolean(localName, value);
                break;

            case "itemLabelsVisible":
                itemLabelsVisible = parseBoolean(localName, value);
                break;

            case "itemLabelFormat":
                itemLabelFormat = parseLabelFormat(localName, value);
                break;

            case "itemLabelNumberFormat":
                itemLabelNumberFormat = parseFormat(localName, value);
                break;

            case "barMargin":
                barMargin = parseInRange(localName, value, 0, 1);
                break;

            case "categoryMargin":
                categoryMargin = parseInRange(localName, value, 0, 1);
                break;

            case "maximumBarWidth":
                maximumBarWidth = parseInRange(localName, value, 0, 1);
                break;

            case "barOutlinesVisible":
                barOutlinesVisible = parseBoolean(localName, value);
                break;

            case "stackedAsPercentages":
                stackedAsPercentages = parseBoolean(localName, value);
                break;

            case "pieStartAngle":
                pieStartAngle = parseDouble(localName, value);
                break;

            case "pieLabelsVisible":
                pieLabelsVisible = parseBoolean(localName, value);
                break;

            case "ringSectionDepth":
                ringSectionDepth = parseInRange(localName, value, 0, 1);
                break;

            default:
                throw new XPathException("Unexpected key/value: " + localName + "/" + value);
        }
    }

    /**
     * Parse text and return boolean. Accepted values are Yes No True False.
     */
    private static boolean parseBoolean(final String name, final String value) throws XPathException {
        if ("true".equalsIgnoreCase(value) || "yes".equalsIgnoreCase(value)) {
            return true;
        } else if ("false".equalsIgnoreCase(value) || "no".equalsIgnoreCase(value)) {
            return false;
        }
        throw cannotConvert(name);
    }

    private static int parseInteger(final String name, final String value) throws XPathException {
        try {
            // also for numbers like 700.0 and 7.0E2
            return new BigDecimal(value).intValueExact();
        } catch (final ArithmeticException | NumberFormatException ex) {
            throw cannotConvert(name);
        }
    }

    private static double parseDouble(final String name, final String value) throws XPathException {
        final double number;
        try {
            number = Double.parseDouble(value);
        } catch (final NumberFormatException ex) {
            throw cannotConvert(name);
        }
        // JFreeChart cannot draw an axis with INF or NaN
        if (Double.isNaN(number) || Double.isInfinite(number)) {
            throw cannotConvert(name);
        }
        return number;
    }

    private static XPathException cannotConvert(final String name) {
        return new XPathException(MessageFormat.format("Unable to convert value of \"{0}\"", name));
    }

    private static int parseIntegerInRange(final String name, final String value, final int minimum, final int maximum) throws XPathException {
        final int number = parseInteger(name, value);
        if (number < minimum || number > maximum) {
            throw new XPathException(MessageFormat.format("Wrong value for \"{0}\", it must be {1,number,0} to {2,number,0}", name, minimum, maximum));
        }
        return number;
    }

    /**
     * Verify the format of a label, like "{0} = {2}". Otherwise the error occurs while drawing the chart.
     */
    private static String parseLabelFormat(final String name, final String value) throws XPathException {
        try {
            new MessageFormat(value);
            return value;
        } catch (final IllegalArgumentException ex) {
            throw new XPathException(MessageFormat.format("Wrong value for \"{0}\": {1}", name, ex.getMessage()));
        }
    }

    private static double parseInRange(final String name, final String value, final double minimum, final double maximum) throws XPathException {
        final double number = parseDouble(name, value);
        if (!(number >= minimum && number <= maximum)) {
            throw new XPathException(MessageFormat.format("Wrong value for \"{0}\"", name));
        }
        return number;
    }

    /**
     * Verify the pattern of a number format.
     */
    private static String parseFormat(final String name, final String value) throws XPathException {
        try {
            new DecimalFormat(value);
            return value;
        } catch (final IllegalArgumentException ex) {
            throw new XPathException(MessageFormat.format("Wrong value for \"{0}\": {1}", name, ex.getMessage()));
        }
    }

    private static RectangleEdge parsePosition(final String name, final String value) throws XPathException {
        switch (value.toLowerCase(Locale.ROOT)) {
            case "top":
                return RectangleEdge.TOP;
            case "bottom":
                return RectangleEdge.BOTTOM;
            case "left":
                return RectangleEdge.LEFT;
            case "right":
                return RectangleEdge.RIGHT;
            default:
                throw new XPathException(MessageFormat.format("Wrong value for \"{0}\"", name));
        }
    }

    private static LineStyle parseLineStyle(final String name, final String value) throws XPathException {
        for (final LineStyle style : LineStyle.values()) {
            if (style.name().equalsIgnoreCase(value)) {
                return style;
            }
        }
        throw new XPathException(MessageFormat.format("Wrong value for \"{0}\"", name));
    }

    /**
     * Style of a line, with the lengths of the dashes and spaces for a line width of 1.
     */
    enum LineStyle {
        SOLID, DASHED(6, 4), DOTTED(1, 2);

        private final float[] lengths;

        LineStyle(final float... lengths) {
            this.lengths = lengths;
        }

        Stroke createStroke(final float width) {
            if (lengths.length == 0) {
                return new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER);
            }
            final float[] dash = new float[lengths.length];
            for (int i = 0; i < dash.length; i++) {
                dash[i] = lengths[i] * Math.max(1, width);
            }
            return new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, dash, 0);
        }
    }

    /**
     * Marks a value, or the values between two values, on an axis.
     *
     * <p>"from" and "to" are a number or date, "to" is null for one value. The label and color can be null.</p>
     */
    static final class Marker {
        private final String from;
        private final String to;
        private final String label;
        private final Color color;

        Marker(final String from, final String to, final String label, final Color color) {
            this.from = from;
            this.to = to;
            this.label = label;
            this.color = color;
        }

        String from() {
            return from;
        }

        String to() {
            return to;
        }

        String label() {
            return label;
        }

        Color color() {
            return color;
        }
    }
}
