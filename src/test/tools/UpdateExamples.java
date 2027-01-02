/*
 * SPDX-FileCopyrightText: 2027 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Updates examples.xml and options.xml of the example application. Java 21 or newer runs this file without compiling it
 * first, in the directory of the project:
 *
 * <pre>java src/test/tools/UpdateExamples.java</pre>
 *
 * <p>The chart type and data in examples.xml are read from the queries, existing names are kept. The charts and defaults in
 * options.xml are measured by ChartOptionsTest. The name, type, limits and example of an option are written by hand.</p>
 */
public class UpdateExamples {

    private static final Path RESOURCES = Path.of("src/main/xar-resources");
    private static final Path EXAMPLES = RESOURCES.resolve("examples.xml");
    private static final Path OPTIONS = RESOURCES.resolve("options.xml");
    // ChartOptionsTest writes this file when options.xml is not correct
    private static final Path MEASURED = Path.of("build/options.xml");

    private static final Pattern CALL = Pattern.compile("stream-render\\(\"(\\w+)\", \\$config, doc\\(\"([a-z-]+\\.xml)\"\\)\\)");

    private record Example(String name, String query, String chart, String data) {
    }

    public static void main(final String[] args) throws Exception {
        if (!Files.exists(EXAMPLES) || !Files.exists(OPTIONS)) {
            System.err.println("Run this in the directory of the project, " + EXAMPLES + " and " + OPTIONS + " must exist.");
            System.exit(2);
        }
        updateExamples();
        // uses the charts of examples.xml
        System.exit(updateOptions() ? 0 : 1);
    }

    private static void updateExamples() throws Exception {
        final Map<String, String> names = readNames();
        final List<Path> queries;
        try (Stream<Path> files = Files.list(RESOURCES.resolve("examples"))) {
            queries = files.filter(file -> file.getFileName().toString().endsWith("-advanced.xq")).sorted().toList();
        }

        final List<Example> examples = new ArrayList<>();
        for (final Path file : queries) {
            final String query = file.getFileName().toString();
            final Matcher call = CALL.matcher(Files.readString(file));
            if (!call.find()) {
                throw new IllegalStateException(file + " must have: stream-render(\"ChartType\", $config, doc(\"data.xml\"))");
            }
            String name = names.remove(query);
            if (name == null) {
                name = createName(call.group(1));
                if (names.containsValue(name) || examples.stream().map(Example::name).anyMatch(name::equals)) {
                    name += " (" + query.replace("-advanced.xq", "") + ")";
                }
                System.out.println("Added " + query + " as \"" + name + "\", please check this name.");
            }
            examples.add(new Example(name, query, call.group(1), call.group(2)));
        }
        names.keySet().forEach(query -> System.out.println("Removed " + query + ", this file does not exist."));
        examples.sort(Comparator.comparing(Example::name, String.CASE_INSENSITIVE_ORDER));

        final String current = Files.readString(EXAMPLES);
        final StringBuilder result = new StringBuilder(current.substring(0, current.indexOf("<examples>"))).append("<examples>\n");
        for (final Example example : examples) {
            result.append("    <example name=\"%s\" query=\"%s\" chart=\"%s\" data=\"%s\"/>\n".formatted(
                    escape(example.name()), example.query(), example.chart(), example.data()));
        }
        result.append("</examples>\n");
        write(EXAMPLES, current, result.toString());
    }

    private static Map<String, String> readNames() throws Exception {
        final NodeList nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(EXAMPLES.toFile()).getElementsByTagName("example");
        final Map<String, String> names = new HashMap<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            final Element example = (Element) nodes.item(i);
            names.put(example.getAttribute("query"), example.getAttribute("name"));
        }
        return names;
    }

    /**
     * Create a name for a chart type, for example "XY line chart" for XYLineChart.
     */
    private static String createName(final String chartType) {
        final StringBuilder name = new StringBuilder();
        for (final String word : chartType.split("(?<=[a-z])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])")) {
            final boolean keep = name.isEmpty() || word.equals(word.toUpperCase(Locale.ROOT));
            name.append(name.isEmpty() ? "" : " ").append(keep ? word : word.toLowerCase(Locale.ROOT));
        }
        return name.toString();
    }

    private static String escape(final String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace("\"", "&quot;");
    }

    private static boolean updateOptions() throws IOException, InterruptedException {
        Files.deleteIfExists(MEASURED);
        Files.createDirectories(MEASURED.getParent());
        System.out.println("Measuring the options of all charts...");
        if (runTest()) {
            System.out.println(OPTIONS + " is up to date.");
            return true;
        }
        if (Files.exists(MEASURED)) {
            final String current = Files.readString(OPTIONS);
            Files.copy(MEASURED, OPTIONS, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Updated " + OPTIONS + ", please review the differences. " + countChanges(current) + " lines are new.");
            if (runTest()) {
                return true;
            }
        }
        System.err.println("ChartOptionsTest fails, see build/reports/tests/test/index.html. "
                + "A new option needs an <option> in options.xml, and a probe in ChartOptionsTest.");
        return false;
    }

    private static long countChanges(final String previous) throws IOException {
        final List<String> lines = previous.lines().toList();
        return Files.readAllLines(OPTIONS).stream().filter(line -> !lines.contains(line)).count();
    }

    private static boolean runTest() throws IOException, InterruptedException {
        final boolean windows = System.getProperty("os.name").startsWith("Windows");
        final Path gradle = Path.of(windows ? "gradlew.bat" : "gradlew").toAbsolutePath();
        final Process process = new ProcessBuilder(gradle.toString(), "--quiet", "test", "--tests", "*ChartOptionsTest")
                .redirectErrorStream(true).redirectOutput(Path.of("build/update-examples.log").toFile()).start();
        return process.waitFor() == 0;
    }

    private static void write(final Path file, final String current, final String content) throws IOException {
        if (content.equals(current)) {
            System.out.println(file + " is up to date.");
        } else {
            Files.writeString(file, content);
            System.out.println("Updated " + file + ".");
        }
    }
}
