/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.apache.commons.io.output.ByteArrayOutputStream;
import org.exist.http.servlets.RequestWrapper;
import org.exist.http.servlets.ResponseWrapper;
import org.exist.storage.BrokerPool;
import org.exist.storage.DBBroker;
import org.exist.test.ExistEmbeddedServer;
import org.exist.xquery.CompiledXQuery;
import org.exist.xquery.XPathException;
import org.exist.xquery.XQuery;
import org.exist.xquery.XQueryContext;
import org.exist.xquery.functions.map.AbstractMapType;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.data.DatasetBuilder;
import org.exist.xquery.modules.jfreechart.exist.MapReader;
import org.exist.xquery.modules.jfreechart.exist.NodeReader;
import org.exist.xquery.value.BinaryValue;
import org.exist.xquery.value.NodeValue;
import org.exist.xquery.value.Sequence;
import org.jfree.data.xy.XYDataset;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Uses nodes from a running database as chart data.
 */
class DatabaseNodesTest {

    private static final String SERIES = """
            <Series name="a"><Item><X>1</X><Y>10</Y></Item><Item><X>2</X><Y>20</Y></Item></Series>,
            <Series name="b"><Item><X>3</X><Y>30</Y></Item></Series>""";

    private static final String OTHER = "<XYDataset><Series name='other'/></XYDataset>";

    private static final String PIE_CHART = """
            import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
            jfreechart:render("PieChart", %s, doc("/db/piedata.xml"))""";

    // a rule of JUnit 4, that also works when it is started and stopped here
    private static final ExistEmbeddedServer SERVER = new ExistEmbeddedServer(true, true);

    @BeforeAll
    static void startDatabase() throws Exception {
        SERVER.startDb();
        query("""
                let $data := <XYDataset>{%s}</XYDataset>
                return (
                    xmldb:store("/db", "data.xml", document { comment { "before" }, $data, comment { "after" } }),
                    xmldb:store("/db", "nested.xml", <charts><p>text</p>{%s, $data, %s}</charts>)
                )""".formatted(SERIES, OTHER, OTHER), (broker, result) -> null);
        for (final String file : listExamples(".xml")) {
            final String xml = Files.readString(InMemoryNodes.EXAMPLES.resolve(file));
            final String literal = '"' + xml.replace("&", "&amp;").replace("\"", "\"\"") + '"';
            query("xmldb:store('/db', '" + file + "', " + literal + ")", (broker, result) -> null);
        }
    }

    @AfterAll
    static void stopDatabase() {
        SERVER.stopDb();
    }

    @Test
    void storedDocument() throws Exception {
        assertDataset(true, "doc('/db/data.xml')");
    }

    @Test
    void storedElement() throws Exception {
        assertDataset(true, "doc('/db/data.xml')/XYDataset");
    }

    @Test
    void storedElementBetweenSiblings() throws Exception {
        assertDataset(true, "doc('/db/nested.xml')/charts/XYDataset[2]");
    }

    @Test
    void inMemoryDocument() throws Exception {
        assertDataset(false, "document { comment { 'before' }, <XYDataset>{" + SERIES + "}</XYDataset> }");
    }

    @Test
    void inMemoryElement() throws Exception {
        assertDataset(false, "<XYDataset>{" + SERIES + "}</XYDataset>");
    }

    @Test
    void inMemoryElementBetweenSiblings() throws Exception {
        assertDataset(false, "<charts>{" + OTHER + ", <XYDataset>{" + SERIES + "}</XYDataset>, " + OTHER + "}</charts>/XYDataset[2]");
    }

    @Test
    void inMemoryElementWithStoredNodes() throws Exception {
        assertDataset(false, "<XYDataset>{doc('/db/data.xml')//Series}</XYDataset>");
    }

    @Test
    void inMemoryDocumentWithStoredNodes() throws Exception {
        assertDataset(false, "document { doc('/db/data.xml')/XYDataset }");
    }

    @Test
    void inMemoryElementAfterStoredNodes() throws Exception {
        assertDataset(false, """
                <charts>{doc('/db/nested.xml')//p, doc('/db/nested.xml')//XYDataset[1], <XYDataset>{
                    doc('/db/data.xml')//Series[1], <Series name="b"><Item><X>3</X><Y>30</Y></Item></Series>
                }</XYDataset>}</charts>/XYDataset[2]""");
    }

    @Test
    void updatedStoredDocument() throws Exception {
        query("""
                xmldb:store("/db", "updated.xml", <XYDataset><Series name="a"><Item><X>1</X><Y>10</Y></Item></Series></XYDataset>)""",
                (broker, result) -> null);
        query("""
                update insert <Item><X>2</X><Y>20</Y></Item> into doc("/db/updated.xml")//Series,
                update insert <Series name="b"><Item><X>3</X><Y>30</Y></Item></Series> into doc("/db/updated.xml")/XYDataset""",
                (broker, result) -> null);
        assertDataset(true, "doc('/db/updated.xml')");
    }

    @ParameterizedTest
    @ValueSource(strings = {"text { 'x' }", "document { 'x' }", "doc('/db/data.xml')//@name"})
    void nodeThatIsNotAnElement(final String node) {
        assertThrows(IllegalArgumentException.class,
                () -> query(node, (broker, result) -> NodeReader.open(broker, (NodeValue) result.itemAt(0))));
    }

    @ParameterizedTest
    @CsvSource({"PieChart, piedata.xml", "BarChart, categorydata.xml", "XYLineChart, xydata.xml", "BubbleChart, xyzdata.xml",
            "TimeSeriesChart, timeseriesdata.xml"})
    void renderFromXQuery(final String chartType, final String dataFile) throws Exception {
        final byte[] stored = render(chartType, "doc('/db/" + dataFile + "')");
        final byte[] inMemory = render(chartType, "<data>{doc('/db/" + dataFile + "')}</data>/*");

        final BufferedImage image = ImageIO.read(new ByteArrayInputStream(stored));
        assertEquals(400, image.getWidth());
        assertEquals(300, image.getHeight());
        assertArrayEquals(stored, inMemory);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "map { 'width': 640, 'height': 200 }",
            "map { 'width': '640', 'height': 200.0, 'title': (), 'legend': true() }",
            "map { 'width': xs:double(640), 'height': <h>200</h>, 'seriesColors': ('red', 'blue') }",
            "parse-json('{\"width\": 640, \"height\": 200, \"legend\": false, \"title\": null, \"seriesColors\": [\"red\", \"blue\"]}')",
            // the old XML structure
            "map:merge(<configuration><width>640</width><height>200</height></configuration>/* ! map:entry(local-name(.), string(.)))"})
    void configurationMaps(final String config) throws Exception {
        assertSvgz(640, 200, query(PIE_CHART.formatted(config), DatabaseNodesTest::readBinary));
    }

    @ParameterizedTest
    @ValueSource(strings = {"render('PieChart3D', map {}, doc('/db/piedata.xml'))", "stream-render('PieChart3D', map {}, doc('/db/piedata.xml'))",
            "render('OverlayChart', map { 'charts': (map { 'type': 'BarChart3D' }, map { 'type': 'LineChart' }) }, doc('/db/climatedata.xml'))"})
    void chartTypesForTests(final String call) {
        final XPathException ex = assertThrows(XPathException.class, () -> query(
                "import module namespace jfreechart = 'http://exist-db.org/xquery/jfreechart'; jfreechart:" + call, DatabaseNodesTest::readBinary));
        assertTrue(ex.getMessage().contains("3D' is not available"), ex.getMessage());
    }

    /**
     * The example application shows these, so it must be possible to copy them to a query.
     */
    @Test
    void examplesOfOptions() throws Exception {
        final Matcher option = Pattern.compile("<option name=\"(\\w+)\"[^>]* example='([^']+)'").matcher(
                Files.readString(Path.of("src/main/xar-resources/options.xml")));
        int count = 0;
        while (option.find()) {
            final String config = "map { '" + option.group(1) + "': " + option.group(2) + " }";
            query(config, (broker, result) -> {
                new Configuration().parse(MapReader.read((AbstractMapType) result.itemAt(0)));
                return null;
            });
            count++;
        }
        assertTrue(count > 40);
    }

    @Test
    void valuesOfConfigurationMap() throws Exception {
        assertEquals(Map.of("text", List.of("a"), "number", List.of("1.5"), "boolean", List.of("true"), "empty", List.of(),
                        "sequence", List.of("a", "2"), "array", List.of("a", "b", "c"), "map", List.of(Map.of("k", List.of("v")))), query("""
                        map { "text": "a", "number": 1.5, "boolean": true(), "empty": (), "sequence": ("a", 2),
                              "array": ["a", ("b", "c")], "map": map { "k": "v" } }""",
                        (broker, result) -> MapReader.read((AbstractMapType) result.itemAt(0))));
    }

    /** Each query uses the result of the function, as $svg, and must return true. */
    @ParameterizedTest
    @ValueSource(strings = {
            "$svg instance of document-node() and count($svg/node()) = 1",
            "$svg/svg:svg/@viewBox = '0 0 640 200'",
            "$svg//svg:text = 'Sales'",
            // browsers do not know svg:svg in HTML, also when the query has this prefix
            "starts-with(serialize($svg), '<svg ') and not(contains(serialize($svg), 'svg:'))",
            "serialize(<div>{$svg}</div>) = '<div>' || serialize($svg) || '</div>'",
            // other data or options have other ids, the same data and options the same ids
            "let $ids := ($svg, jfreechart:convert('PieChart', map {}, doc('/db/piedata.xml')))//@id return count(distinct-values($ids)) = count($ids)",
            "deep-equal($svg, jfreechart:convert('PieChart', $config, doc('/db/piedata.xml')))",
            "every $id in jfreechart:convert('PieChart', map { 'svgIdPrefix': 'myImage' }, doc('/db/piedata.xml'))//@id satisfies starts-with($id, 'myImage-')",
            // stored in the database, and read again
            "deep-equal(doc(xmldb:store('/db', 'chart.svg', $svg)), $svg)",
            "let $changed := <g xmlns='http://www.w3.org/2000/svg'>{$svg//svg:text}</g> return count($changed/*) = count($svg//svg:text)"})
    void svgDocument(final String condition) throws Exception {
        assertEquals("true", query("""
                declare namespace svg = "http://www.w3.org/2000/svg";
                import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
                let $config := map { "title": "Sales", "width": 640, "height": 200, "imageType": "svg" }
                let $svg := jfreechart:convert("PieChart", $config, doc("/db/piedata.xml"))
                return\s""" + condition, (broker, result) -> result.getStringValue()));
    }

    /** For example in a scheduled job. */
    @Test
    void svgDocumentWithoutHttpResponse() throws Exception {
        final BrokerPool pool = SERVER.getBrokerPool();
        try (final DBBroker broker = pool.get(Optional.of(pool.getSecurityManager().getSystemSubject()))) {
            final Sequence result = pool.getXQueryService().execute(broker, """
                    import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
                    jfreechart:convert("PieChart", map {}, doc("/db/piedata.xml"))/*/name()""", null);
            assertEquals("svg", result.getStringValue());
        }
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "'Nonsense', map {}, doc('/db/piedata.xml') | Unknown chart type 'Nonsense'.",
            "'PieChart3D', map {}, doc('/db/piedata.xml') | 3D' is not available",
            "'PieChart', map { 'widht': 640 }, doc('/db/piedata.xml') | widht",
            "'PieChart', map { 'svgIdPrefix': '2027' }, doc('/db/piedata.xml') | Wrong value for \"svgIdPrefix\"",
            "'PieChart', map {}, doc('/db/xydata.xml') | Expected <PieDataset> in the chart data, but found <XYDataset>.",
            "'PieChart', map {}, () | XPTY0004"}, quoteCharacter = '`')
    void errorsOfSvgDocument(final String arguments, final String message) {
        final XPathException ex = assertThrows(XPathException.class, () -> query(
                "import module namespace jfreechart = 'http://exist-db.org/xquery/jfreechart'; jfreechart:convert(" + arguments + ")",
                (broker, result) -> result));
        assertTrue(ex.getMessage().contains(message), ex.getMessage());
    }

    /** The type of the parameter is a map. */
    @ParameterizedTest
    @ValueSource(strings = {"<configuration><width>640</width></configuration>", "'width'", "()", "(map {}, map {})"})
    void configurationsThatAreNotAMap(final String config) {
        final XPathException ex = assertThrows(XPathException.class, () -> query(PIE_CHART.formatted(config), DatabaseNodesTest::readBinary));
        assertTrue(ex.getMessage().contains("XPTY0004"), ex.getMessage());
    }

    @Test
    void unknownOption() {
        final XPathException ex = assertThrows(XPathException.class,
                () -> query(PIE_CHART.formatted("map { 'widht': 640 }"), DatabaseNodesTest::readBinary));
        assertTrue(ex.getMessage().contains("widht"), ex.getMessage());
    }

    @Test
    void invalidTypesFromXQuery() {
        final XPathException chartType = assertThrows(XPathException.class, () -> render("Nonsense", "doc('/db/xydata.xml')"));
        assertTrue(chartType.getMessage().contains("Unknown chart type 'Nonsense'."), chartType.getMessage());

        final XPathException imageType = assertThrows(XPathException.class, () -> query("""
                import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
                jfreechart:render("PieChart", map { "imageType": "gif" }, doc("/db/piedata.xml"))""",
                DatabaseNodesTest::readBinary));
        assertTrue(imageType.getMessage().contains("Unknown image type 'gif'."), imageType.getMessage());
    }

    @Test
    void errorInJFreeChart() throws Exception {
        // the renderer of JFreeChart throws a NullPointerException for a line that goes back
        final String data = Files.readString(InMemoryNodes.EXAMPLES.resolve("splinedata.xml")).replaceFirst("(?s)^.*?(?=<XYDataset)", "")
                .replaceFirst("<X>[^<]*</X>", "<X>1E18</X>");
        final XPathException ex = assertThrows(XPathException.class, () -> render("XYBezierChart", data));
        assertTrue(ex.getMessage().contains("Unable to create the XYBezierChart with this configuration and data"), ex.getMessage());
    }

    @Test
    void timeSeriesFromXQueryDates() throws Exception {
        query("""
                <XYDataset><Series name="s">{
                    for $day in 0 to 2
                    return <Item><X>{xs:date("2026-12-30Z") + $day * xs:dayTimeDuration("P1D")}</X><Y>{$day}</Y></Item>
                }</Series></XYDataset>""", (broker, result) -> {
            final XYDataset dataset = DatasetBuilder.readTimeSeriesDataset(
                    NodeReader.open(broker, (NodeValue) result.itemAt(0)), TimeZone.getTimeZone("UTC"));
            assertEquals(3, dataset.getItemCount(0));
            assertEquals(Instant.parse("2027-01-01T00:00:00Z").toEpochMilli(), dataset.getXValue(0, 2));
            return null;
        });
    }

    @ParameterizedTest
    @MethodSource("exampleQueries")
    void examples(final String file) throws Exception {
        final String example = Files.readString(InMemoryNodes.EXAMPLES.resolve(file))
                .replace("jfreechart:stream-render(", "jfreechart:render(")
                .replace("doc(\"", "doc(\"/db/")
                .replace("doc('", "doc('/db/");
        final String asPng = example.replace("request:get-parameter(\"imageType\", \"svgz\")", "\"png\"");
        assertNotEquals(example, asPng);
        final BufferedImage image = ImageIO.read(new ByteArrayInputStream(query(asPng, DatabaseNodesTest::readBinary)));
        assertTrue(example.contains("\"width\": " + image.getWidth()));
        assertTrue(example.contains("\"height\": " + image.getHeight()));
        assertSvgz(image.getWidth(), image.getHeight(), query(example, DatabaseNodesTest::readBinary));
    }

    private static List<String> exampleQueries() throws IOException {
        final List<String> examples = listExamples(".xq");
        assertTrue(examples.size() > 20);
        return examples;
    }

    /** Compressed SVG is the default image type. */
    private static void assertSvgz(final int width, final int height, final byte[] image) throws IOException {
        try (final InputStream is = new GZIPInputStream(new ByteArrayInputStream(image))) {
            final String svg = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(svg.contains("viewBox=\"0 0 " + width + " " + height + "\""));
            // Batik writes a line break before the last character
            assertTrue(svg.replaceAll("\\s", "").endsWith("</svg>"));
        }
    }

    private static List<String> listExamples(final String extension) throws IOException {
        try (final Stream<Path> files = Files.list(InMemoryNodes.EXAMPLES)) {
            return files.map(file -> file.getFileName().toString()).filter(name -> name.endsWith(extension)).sorted().toList();
        }
    }

    @Test
    void invalidDataFromXQuery() {
        final XPathException ex = assertThrows(XPathException.class, () -> render("PieChart", "doc('/db/xydata.xml')"));
        assertTrue(ex.getMessage().contains("Expected <PieDataset> in the chart data, but found <XYDataset>."), ex.getMessage());
    }

    private static byte[] render(final String chartType, final String data) throws Exception {
        return query("""
                import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
                jfreechart:render("%s", map { "imageType": "png" }, %s)""".formatted(chartType, data),
                DatabaseNodesTest::readBinary);
    }

    private static byte[] readBinary(final DBBroker broker, final Sequence result) throws Exception {
        final ByteArrayOutputStream os = new ByteArrayOutputStream();
        ((BinaryValue) result.itemAt(0)).streamBinaryTo(os);
        return os.toByteArray();
    }

    private static void assertDataset(final boolean stored, final String query) throws Exception {
        query(query, (broker, result) -> {
            assertEquals(1, result.getItemCount());
            final NodeValue node = (NodeValue) result.itemAt(0);
            assertEquals(stored ? NodeValue.PERSISTENT_NODE : NodeValue.IN_MEMORY_NODE, node.getImplementationType());

            // twice, as reading must not change the node
            for (int i = 0; i < 2; i++) {
                final XYDataset dataset = DatasetBuilder.readXYDataset(NodeReader.open(broker, node));
                assertEquals(2, dataset.getSeriesCount());
                assertEquals("a", dataset.getSeriesKey(0));
                assertEquals("b", dataset.getSeriesKey(1));
                assertEquals(2, dataset.getItemCount(0));
                assertEquals(1, dataset.getItemCount(1));
                assertEquals(1.0, dataset.getX(0, 0));
                assertEquals(10.0, dataset.getY(0, 0));
                assertEquals(2.0, dataset.getX(0, 1));
                assertEquals(20.0, dataset.getY(0, 1));
                assertEquals(3.0, dataset.getX(1, 0));
                assertEquals(30.0, dataset.getY(1, 0));
            }
            return null;
        });
    }

    @FunctionalInterface
    interface ResultReader<T> {
        T read(DBBroker broker, Sequence result) throws Exception;
    }

    static <T> T query(final String query, final ResultReader<T> resultReader) throws Exception {
        final BrokerPool pool = SERVER.getBrokerPool();
        final XQuery xquery = pool.getXQueryService();
        try (final DBBroker broker = pool.get(Optional.of(pool.getSecurityManager().getSystemSubject()))) {
            final XQueryContext context = new XQueryContext(pool);
            // the functions of the module need a HTTP response
            context.setHttpContext(new XQueryContext.HttpContext(stub(RequestWrapper.class), stub(ResponseWrapper.class), null));
            final CompiledXQuery compiled = xquery.compile(context, query);
            try {
                return resultReader.read(broker, xquery.execute(broker, compiled, null, false));
            } finally {
                context.runCleanupTasks();
                context.reset();
            }
        }
    }

    private static <T> T stub(final Class<T> type) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> null));
    }
}
