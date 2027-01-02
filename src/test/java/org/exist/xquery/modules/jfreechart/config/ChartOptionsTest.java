/*
 * SPDX-FileCopyrightText: 2027 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.config;

import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.InMemoryNodes;
import org.exist.xquery.modules.jfreechart.chart.JFreeChartFactory;
import org.exist.xquery.modules.jfreechart.exist.NodeReader;
import org.exist.xquery.modules.jfreechart.render.RendererFactory;
import org.jfree.chart.JFreeChart;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Verifies options.xml, the list of options that the example application shows for each chart.
 *
 * <p>JFreeChart decides which options a chart type has: an option is in the list when it changes the image. The default
 * is the value that gives the same image as a configuration without the option.</p>
 */
public class ChartOptionsTest {

    private static final Path RESOURCES = Path.of("src/main/xar-resources");
    private static final Path OPTIONS = RESOURCES.resolve("options.xml");
    private static final Path EXPECTED = Path.of("build/options.xml");

    // keys of the maps of a combined chart and a marker, and the values of legendPosition
    private static final Set<String> NO_OPTIONS = Set.of("type", "weight", "sharedRangeAxis", "value", "from", "to", "label", "color",
            "top", "bottom", "left", "right");

    /**
     * How to find out if an option has an effect.
     *
     * @param with     other options that are needed for the effect
     * @param values   values that change the image
     * @param defaults values that can be the default, the first one that does not change the image is used
     */
    private record Probe(Map<String, ?> with, List<?> values, List<?> defaults) {
    }

    // is replaced by the name of the first section of a pie
    private static final String FIRST_KEY = "FIRST_KEY";

    private static final Pattern STYLE = Pattern.compile("style=\"([^\"]*)\"");

    private static final Map<String, Probe> PROBES = createProbes();

    private static Map<String, Probe> createProbes() {
        final Map<String, Probe> probes = new LinkedHashMap<>();
        final Map<String, ?> none = Map.of();
        final Map<String, ?> title = Map.of("title", "Title");
        final Map<String, ?> legend = Map.of("legend", true);
        final Map<String, ?> labels = Map.of("categoryAxisLabel", "C", "valueAxisLabel", "V", "timeAxisLabel", "T",
                "domainAxisLabel", "D", "rangeAxisLabel", "R");
        final Map<String, ?> itemLabels = Map.of("itemLabelsVisible", true);
        final Map<String, ?> generator = Map.of("categoryItemLabelGeneratorClass", "StandardCategoryItemLabelGenerator");
        final Map<String, ?> gridlines = Map.of("domainGridlinesVisible", true, "rangeGridlinesVisible", true);
        final List<Integer> fontSizes = List.of(8, 9, 10, 11, 12, 14, 16, 18, 20, 24);
        final List<? extends Number> parts = List.of(0, 0.02, 0.05, 0.1, 0.15, 0.2, 0.25, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1);

        probes.put("imageType", new Probe(none, List.of("png"), List.of("svgz")));
        probes.put("width", new Probe(none, List.of(444), List.of(400)));
        probes.put("height", new Probe(none, List.of(333), List.of(300)));
        probes.put("title", new Probe(none, List.of("Title"), List.of()));
        probes.put("subtitle", new Probe(none, List.of("Subtitle"), List.of()));
        probes.put("fontFamily", new Probe(Map.of("title", "Title"), List.of("Serif"), List.of()));
        probes.put("titleFontSize", new Probe(title, List.of(31), fontSizes));
        probes.put("labelFontSize", new Probe(labels, List.of(31), fontSizes));
        probes.put("tickLabelFontSize", new Probe(none, List.of(31), fontSizes));
        probes.put("legendFontSize", new Probe(legend, List.of(31), fontSizes));
        probes.put("itemLabelFontSize", new Probe(itemLabels, List.of(31), fontSizes));
        probes.put("titleColor", new Probe(title, List.of("red"), List.of("black")));
        probes.put("textColor", new Probe(title, List.of("red"), List.of()));
        probes.put("orientation", new Probe(none, List.of("Vertical"), List.of("Horizontal")));
        probes.put("legend", new Probe(none, List.of(true), List.of(false)));
        probes.put("legendPosition", new Probe(legend, List.of("top", "left"), List.of("bottom", "right")));
        probes.put("chartBackgroundColor", new Probe(none, List.of("red"), List.of("white")));
        probes.put("plotBackgroundColor", new Probe(none, List.of("red"), List.of("white")));
        probes.put("padding", new Probe(none, List.of(33), List.of(0)));
        probes.put("borderVisible", new Probe(none, List.of(true), List.of(false)));
        probes.put("borderColor", new Probe(Map.of("borderVisible", true), List.of("red"), List.of("black")));
        probes.put("outlineVisible", new Probe(none, List.of(false), List.of(true)));
        probes.put("outlineColor", new Probe(none, List.of("red"), List.of("gray")));
        probes.put("foregroundAlpha", new Probe(none, List.of(0.37), List.of(1, 0.5)));
        probes.put("charts", new Probe(none, List.of(List.of(Map.of("type", "BarChart"), Map.of("type", "LineChart")),
                List.of(Map.of("type", "BarChart"), Map.of("type", "AreaChart")),
                List.of(Map.of("type", "CandlestickChart"), Map.of("type", "TimeSeriesChart"))), List.of()));
        probes.put("tooltips", new Probe(none, List.of(true), List.of(false)));
        probes.put("urls", new Probe(none, List.of(true), List.of(false)));

        for (final String axis : List.of("category", "value", "time", "domain", "range")) {
            probes.put(axis + "AxisLabel", new Probe(legend, List.of("Label"), List.of()));
            probes.put(axis + "AxisColor", new Probe(labels, List.of("red"), List.of()));
        }
        for (final String axis : List.of("domain", "range")) {
            probes.put(axis + "AxisVisible", new Probe(none, List.of(false), List.of(true)));
            probes.put(axis + "Inverted", new Probe(none, List.of(true), List.of(false)));
            probes.put(axis + "Logarithmic", new Probe(none, List.of(true), List.of(false)));
            probes.put(axis + "LowerBound", new Probe(none, List.of(-7.5, 3.3), List.of()));
            probes.put(axis + "UpperBound", new Probe(none, List.of(137.5), List.of()));
            probes.put(axis + "LowerMargin", new Probe(Map.of(axis + "AutoRangeIncludesZero", false), List.of(0.77), parts));
            probes.put(axis + "UpperMargin", new Probe(none, List.of(0.77), parts));
            probes.put(axis + "AutoRangeIncludesZero", new Probe(none, List.of(false), List.of(true)));
            probes.put(axis + "TickUnit", new Probe(none, List.of(7, 0.7, 70), List.of()));
            // there are only other numbers on a short axis
            probes.put(axis + "IntegerTickUnits", new Probe(Map.of(axis + "LowerBound", 0, axis + "UpperBound", 1.1), List.of(true), List.of(false)));
            probes.put(axis + "NumberFormat", new Probe(none, List.of("'n'0.000"), List.of()));
            probes.put(axis + "GridlinesVisible", new Probe(none, List.of(true), List.of(false)));
            probes.put(axis + "ZeroBaselineVisible", new Probe(none, List.of(false), List.of(true)));
            probes.put(axis + "Markers", new Probe(none, List.of(10, 0.5, "2026-01-05", "2026-03-01"), List.of()));
            probes.put(axis + "GridbandsVisible", new Probe(Map.of("use" + axis.substring(0, 1).toUpperCase() + axis.substring(1) + "SymbolAxis", true),
                    List.of(true), List.of(false)));
        }
        probes.put("useDomainSymbolAxis", new Probe(none, List.of(true), List.of(false)));
        probes.put("useRangeSymbolAxis", new Probe(none, List.of(true), List.of(false)));
        probes.put("useDomainNumberAxis", new Probe(none, List.of(true), List.of(false)));
        probes.put("timeLowerBound", new Probe(none, List.of("2025-12-01"), List.of()));
        probes.put("timeUpperBound", new Probe(none, List.of("2028-02-01"), List.of()));
        probes.put("dateFormat", new Probe(none, List.of("yyyy G"), List.of()));
        probes.put("timeZone", new Probe(Map.of("dateFormat", "HH:mm", "timeLowerBound", "2025-12-01T00:00:00Z",
                "timeUpperBound", "2028-02-01T00:00:00Z"), List.of("Asia/Kolkata"), List.of("UTC")));
        probes.put("domainVerticalTickLabels", new Probe(none, List.of(true), List.of(false)));
        probes.put("categoryLabelPositions", new Probe(none, List.of("UP_90"), List.of()));
        probes.put("gridlineColor", new Probe(gridlines, List.of("red"), List.of("silver")));
        probes.put("domainCyclePeriod", new Probe(none, List.of(5), List.of()));

        probes.put("seriesColors", new Probe(legend, List.of(List.of("pink", "cyan")), List.of()));
        probes.put("lineWidth", new Probe(none, List.of(5), List.of(1, 0.5, 2)));
        probes.put("lineStyles", new Probe(none, List.of("dotted"), List.of("solid")));
        probes.put("linesVisible", new Probe(none, List.of(true, false), List.of(true, false)));
        probes.put("shapesVisible", new Probe(none, List.of(true, false), List.of(true, false)));
        probes.put("onlyShape", new Probe(none, List.of(true), List.of(false)));
        probes.put("itemLabelsVisible", new Probe(none, List.of(true), List.of(false)));
        probes.put("itemLabelFormat", new Probe(itemLabels, List.of("{0}!"), List.of("{2}")));
        probes.put("itemLabelNumberFormat", new Probe(itemLabels, List.of("'n'0.000"), List.of("0.##")));
        probes.put("categoryItemLabelGeneratorClass", new Probe(none, List.of(generator.get("categoryItemLabelGeneratorClass")), List.of()));
        probes.put("categoryItemLabelGeneratorParameter", new Probe(generator, List.of("{0}!"), List.of("{2}")));
        probes.put("categoryItemLabelGeneratorNumberFormat", new Probe(generator, List.of("'n'0.000"), List.of("0")));
        probes.put("barWidth", new Probe(none, List.of(0.13), parts));
        probes.put("barMargin", new Probe(none, List.of(0.77), parts));
        probes.put("categoryMargin", new Probe(none, List.of(0.77), parts));
        probes.put("maximumBarWidth", new Probe(none, List.of(0.013), List.of(1)));
        probes.put("barOutlinesVisible", new Probe(none, List.of(true, false), List.of(true, false)));
        probes.put("stackedAsPercentages", new Probe(none, List.of(true), List.of(false)));
        probes.put("useYInterval", new Probe(none, List.of(true), List.of(false)));
        probes.put("dotWidth", new Probe(none, List.of(7), List.of(1)));
        probes.put("dotHeight", new Probe(none, List.of(7), List.of(1)));
        probes.put("histogramBins", new Probe(none, List.of(3), List.of(10)));

        probes.put("sectionColors", new Probe(none, List.of(List.of("pink", "cyan"), Map.of(FIRST_KEY, "pink")), List.of()));
        probes.put("sectionColorsDelimiter", new Probe(Map.of("sectionColors", FIRST_KEY + ",pink"), List.of(";"), List.of(",")));
        probes.put("pieLabelsVisible", new Probe(none, List.of(false), List.of(true)));
        probes.put("pieSectionLabel", new Probe(none, List.of("{0}!"), List.of("{0}")));
        probes.put("pieSectionNumberFormat", new Probe(Map.of("pieSectionLabel", "{1}"), List.of("'n'0.000"), List.of("0")));
        probes.put("pieSectionPercentFormat", new Probe(Map.of("pieSectionLabel", "{2}"), List.of("'n'0.000"), List.of("0.0%")));
        probes.put("pieExplodedSections", new Probe(none, List.of(Map.of(FIRST_KEY, 0.5)), List.of()));
        probes.put("pieStartAngle", new Probe(none, List.of(33), List.of(90)));
        probes.put("pieSectionOutlinesVisible", new Probe(none, List.of(false), List.of(true)));
        probes.put("pieShadowColor", new Probe(none, List.of("red"), List.of()));
        probes.put("ringSectionDepth", new Probe(none, List.of(0.77), parts));
        probes.put("tableOrder", new Probe(none, List.of("Row"), List.of("Column")));
        return probes;
    }

    /**
     * The charts of a combined chart, these are the same as in the examples.
     */
    private static Map<String, ?> getRequiredOptions(final String chartType) {
        return switch (chartType) {
            case "CombinedDomainChart" -> Map.of("charts", List.of(Map.of("type", "CandlestickChart", "weight", 3), Map.of("type", "TimeSeriesBarChart")));
            case "CombinedRangeChart" -> Map.of("charts", List.of(Map.of("type", "BarChart", "weight", 2), Map.of("type", "LineChart", "orientation", "Vertical")));
            case "OverlayChart" -> Map.of("charts", List.of(Map.of("type", "BarChart"), Map.of("type", "LineChart")));
            case "CyclicXYLineChart" -> Map.of("domainCyclePeriod", 12);
            default -> Map.of();
        };
    }

    @Test
    public void effects() throws Exception {
        final Map<String, String> charts = new TreeMap<>();
        for (final Link link : readLinks()) {
            charts.putIfAbsent(link.chartType(), link.data());
        }

        // for each option and default, the chart types
        final Map<String, Map<String, Set<String>>> found = new ConcurrentHashMap<>();
        charts.entrySet().parallelStream().forEach(chart -> findOptions(chart.getKey(), chart.getValue(), found));

        // these are not available for users, so these are not in options.xml
        final Map<String, Map<String, Set<String>>> testOnly = new ConcurrentHashMap<>();
        JFreeChartFactory.TEST_CHART_TYPES.parallelStream().forEach(type ->
                findOptions(type, type.equals("PieChart3D") ? "piedata.xml" : "salesdata.xml", testOnly));
        assertEquals(JFreeChartFactory.TEST_CHART_TYPES, testOnly.get("title").get(""));

        final StringBuilder expected = new StringBuilder();
        for (final String line : Files.readAllLines(OPTIONS)) {
            final Matcher option = Pattern.compile("(    <option name=\"(\\w+)\"[^>]*?)/?>").matcher(line);
            if (option.matches()) {
                final Map<String, Set<String>> types = found.getOrDefault(option.group(2), Map.of());
                expected.append(option.group(1)).append(types.isEmpty() ? "/>\n" : ">\n");
                types.forEach((value, names) -> expected.append("        <charts").append(value.isEmpty() ? "" : " default=\"" + value + "\"")
                        .append('>').append(String.join(" ", names)).append("</charts>\n"));
                expected.append(types.isEmpty() ? "" : "    </option>\n");
            } else if (!line.startsWith("        <charts") && !line.equals("    </option>")) {
                expected.append(line).append('\n');
            }
        }
        if (!expected.toString().equals(Files.readString(OPTIONS))) {
            Files.createDirectories(EXPECTED.getParent());
            Files.writeString(EXPECTED, expected);
        }
        assertEquals("The charts in options.xml are not correct. Check the differences with " + EXPECTED + ", and copy it to " + OPTIONS + ".",
                expected.toString(), Files.readString(OPTIONS));
    }

    private static void findOptions(final String chartType, final String dataFile, final Map<String, Map<String, Set<String>>> found) {
        try {
            final List<String> variants = createVariants(Files.readString(InMemoryNodes.EXAMPLES.resolve(dataFile)));
            assertNotNull(chartType + " cannot be created", render(chartType, variants.get(0), getRequiredOptions(chartType)));
            final Map<List<?>, Optional<String>> images = new HashMap<>();
            PROBES.forEach((name, probe) -> {
                final Map<String, Object> options = new LinkedHashMap<>(getRequiredOptions(chartType));
                options.putAll(probe.with());
                if (!"imageType".equals(name)) {
                    options.put("imageType", "svg");
                }
                for (final String data : variants) {
                    // the chart type may not support the other options, and then this one has no effect
                    final Optional<String> image = images.computeIfAbsent(List.of(data, options),
                            key -> Optional.ofNullable(render(chartType, data, options)));
                    if (image.isPresent() && isChanged(chartType, data, options, name, probe.values(), image.get())) {
                        final String defaultValue = probe.defaults().stream()
                                .filter(value -> image.get().equals(render(chartType, data, with(options, name, value))))
                                .map(String::valueOf).findFirst().orElse("");
                        final Map<String, Set<String>> types = found.computeIfAbsent(name, key -> new TreeMap<>());
                        synchronized (types) {
                            types.computeIfAbsent(defaultValue, key -> new TreeSet<>()).add(chartType);
                        }
                        break;
                    }
                }
            });
        } catch (final Exception ex) {
            throw new IllegalStateException(chartType, ex);
        }
    }

    /**
     * Some options only have an effect for negative values, or for more than one series.
     */
    private static List<String> createVariants(final String data) {
        final List<String> variants = new ArrayList<>();
        variants.add(data);
        variants.add(data.replaceAll("<(Value|Y)>([0-9.]+)</", "<$1>-$2</"));
        final Matcher series = Pattern.compile("(?s)<Series name=\"([^\"]*)\".*?</Series>").matcher(data);
        if (series.find()) {
            variants.add(data.substring(0, series.end()) + series.group().replaceFirst("name=\"", "name=\"Copy of ") + data.substring(series.end()));
        }
        return variants;
    }

    private static boolean isChanged(final String chartType, final String data, final Map<String, ?> options, final String name,
                                     final List<?> values, final String image) {
        return values.stream().map(value -> render(chartType, data, with(options, name, value)))
                .anyMatch(changed -> changed != null && !changed.equals(image));
    }

    private static Map<String, ?> with(final Map<String, ?> options, final String name, final Object value) {
        final Map<String, Object> result = new LinkedHashMap<>(options);
        result.put(name, value);
        return result;
    }

    /**
     * @return the image, or null when the chart type does not support the options
     */
    private static String render(final String chartType, final String data, final Map<String, ?> options) {
        try {
            final Matcher key = Pattern.compile("<Key>([^<]*)</Key>").matcher(data);
            final Configuration config = new Configuration();
            config.parse(replaceKey(options, key.find() ? key.group(1) : ""));
            final JFreeChart chart = JFreeChartFactory.createJFreeChart(chartType, config, NodeReader.open(null, InMemoryNodes.parse(data)));
            final String image = new String(RendererFactory.getRenderer(config.getImageType()).render(chart, config).toByteArray(),
                    StandardCharsets.ISO_8859_1);
            return STYLE.matcher(image).replaceAll(style -> Matcher.quoteReplacement(normalizeStyle(style.group(1))));
        } catch (final Exception ex) {
            if (isRejected(ex)) {
                return null;
            }
            throw new AssertionError("Unexpected exception for " + chartType + " with " + options, ex);
        }
    }

    /**
     * Only the code of this project rejects options, other exceptions are bugs.
     */
    private static boolean isRejected(final Exception ex) {
        return (ex instanceof XPathException || ex.getClass() == IllegalArgumentException.class)
                && ex.getStackTrace()[0].getClassName().startsWith("org.exist.xquery.modules.jfreechart.");
    }

    /**
     * The order of the properties is not always the same. The ends and corners of lines are not an option, but are
     * different when a style is set.
     */
    private static String normalizeStyle(final String style) {
        return Arrays.stream(style.split(";")).map(String::trim)
                .filter(property -> !property.isEmpty() && !property.matches("stroke-(linecap|linejoin|miterlimit):.*"))
                .sorted().collect(Collectors.joining(";", "style=\"", "\""));
    }

    private static Map<String, ?> replaceKey(final Map<String, ?> options, final String key) {
        final Map<String, Object> result = new LinkedHashMap<>();
        options.forEach((name, value) -> {
            if (value instanceof final Map<?, ?> map && map.containsKey(FIRST_KEY)) {
                result.put(name, Map.of(key, map.get(FIRST_KEY)));
            } else {
                result.put(name, value instanceof final String text ? text.replace(FIRST_KEY, key) : value);
            }
        });
        return result;
    }

    @Test
    public void allOptions() throws Exception {
        final Set<String> names = new TreeSet<>();
        final Matcher matcher = Pattern.compile("case \"([a-zA-Z]+)\":").matcher(
                Files.readString(Path.of("src/main/java/org/exist/xquery/modules/jfreechart/config/Configuration.java")));
        while (matcher.find()) {
            if (!NO_OPTIONS.contains(matcher.group(1))) {
                names.add(matcher.group(1));
            }
        }
        final List<String> documented = readOptions().stream().map(option -> option.getAttribute("name")).toList();
        assertEquals(names, new TreeSet<>(documented));
        assertEquals("The options must be sorted by name", documented.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList(), documented);
        assertEquals(names.size(), documented.size());
        assertEquals(names, new TreeSet<>(PROBES.keySet()));
    }

    @Test
    public void types() throws Exception {
        for (final Element option : readOptions()) {
            final String name = option.getAttribute("name");
            final String type = option.getAttribute("type");

            // DatabaseNodesTest verifies the examples
            assertEquals(name, !"boolean".equals(type) && !option.hasAttribute("values") && !option.hasAttribute("minimum") && !option.hasAttribute("above"),
                    option.hasAttribute("example"));

            if (option.hasAttribute("values")) {
                for (final String value : option.getAttribute("values").split(" ")) {
                    assertValid(name, value);
                }
                assertInvalid(name, "other");
                continue;
            }
            switch (type) {
                case "text", "date" -> assertValid(name, "a");
                case "boolean" -> {
                    assertValid(name, true);
                    assertValid(name, false);
                    assertInvalid(name, "maybe");
                }
                case "integer", "number" -> verifyNumber(option);
                case "color" -> {
                    assertValid(name, "orange");
                    assertValid(name, "1E90FF");
                    assertInvalid(name, "nocolor");
                }
                case "number format" -> {
                    assertValid(name, "#,##0.00");
                    assertInvalid(name, "0.0.0");
                }
                case "label format" -> {
                    assertValid(name, "{0} = {2}");
                    assertInvalid(name, "{");
                }
                case "date format" -> {
                    assertValid(name, "d MMM yyyy");
                    assertInvalid(name, "b");
                }
                case "time zone" -> {
                    assertValid(name, "Europe/Amsterdam");
                    assertInvalid(name, "Nowhere");
                }
                case "list of colors" -> assertValid(name, List.of("orange", "1E90FF"));
                case "map or list of colors" -> {
                    assertValid(name, List.of("orange", "1E90FF"));
                    assertValid(name, Map.of("a", "orange"));
                }
                case "map of numbers" -> {
                    assertValid(name, Map.of("a", 0.5));
                    assertInvalid(name, 0.5);
                }
                case "list of maps" -> assertInvalid(name, List.of(Map.of("unknown", 1)));
                default -> throw new AssertionError("Unknown type " + type + " for " + name);
            }
        }
    }

    private static void verifyNumber(final Element option) {
        final String name = option.getAttribute("name");
        final boolean integer = "integer".equals(option.getAttribute("type"));
        final double step = integer ? 1 : 0.001;
        assertInvalid(name, "text");
        if (integer) {
            assertInvalid(name, 1.5);
        } else {
            assertValid(name, 0.5 + (option.hasAttribute("minimum") ? Double.parseDouble(option.getAttribute("minimum")) : 0));
        }
        if (option.hasAttribute("above")) {
            assertInvalid(name, option.getAttribute("above"));
            assertValid(name, Double.parseDouble(option.getAttribute("above")) + step);
        } else if (option.hasAttribute("minimum")) {
            assertValid(name, option.getAttribute("minimum"));
            assertInvalid(name, Double.parseDouble(option.getAttribute("minimum")) - step);
        } else {
            assertValid(name, -1_000_000);
        }
        if (option.hasAttribute("maximum")) {
            assertValid(name, option.getAttribute("maximum"));
            assertInvalid(name, Double.parseDouble(option.getAttribute("maximum")) + step);
        } else {
            assertValid(name, 1_000_000);
        }
    }

    private static void assertValid(final String name, final Object value) {
        try {
            parse(name, value);
        } catch (final XPathException | IllegalArgumentException ex) {
            throw new AssertionError(name + " = " + value, ex);
        }
    }

    private static void assertInvalid(final String name, final Object value) {
        final Exception ex = assertThrows(name + " = " + value, Exception.class, () -> parse(name, value));
        assertTrue(name + " = " + value, ex instanceof XPathException || ex instanceof IllegalArgumentException);
    }

    private static void parse(final String name, final Object value) throws XPathException {
        final Configuration config = new Configuration();
        config.parse(Map.of(name, value));
        RendererFactory.getRenderer(config.getImageType());
    }

    /**
     * The page must show the options of the chart that the query creates.
     */
    @Test
    public void chartTypesOfThePage() throws Exception {
        final List<Link> links = readLinks();
        assertFalse(links.isEmpty());
        for (final Link link : links) {
            final Matcher query = Pattern.compile("stream-render\\(\"(\\w+)\"").matcher(Files.readString(RESOURCES.resolve(link.query())));
            assertTrue(link.query(), query.find());
            assertEquals(link.query(), query.group(1), link.chartType());
            assertNotEquals(link.query(), "", link.data());
        }
    }

    private record Link(String query, String data, String chartType) {
    }

    private static List<Link> readLinks() throws Exception {
        final List<Link> links = new ArrayList<>();
        for (final Element link : getElements(RESOURCES.resolve("index.html"), "a")) {
            links.add(new Link(link.getAttribute("href"), link.getAttribute("data-xml").replace("examples/", ""), link.getAttribute("data-chart")));
        }
        return links;
    }

    private static List<Element> readOptions() throws Exception {
        return getElements(OPTIONS, "option");
    }

    private static List<Element> getElements(final Path file, final String name) throws Exception {
        final Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file.toFile());
        final NodeList nodes = document.getElementsByTagName(name);
        final List<Element> elements = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            final Node node = nodes.item(i);
            elements.add((Element) node);
        }
        return elements;
    }
}
