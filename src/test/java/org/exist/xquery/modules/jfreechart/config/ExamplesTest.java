/*
 * SPDX-FileCopyrightText: 2027 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.config;

import org.exist.xquery.modules.jfreechart.InMemoryNodes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Element;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies examples.xml, the list of charts on the page of the example application.
 */
class ExamplesTest {

    private static final Path EXAMPLES = Path.of("src/main/xar-resources/examples.xml");

    /**
     * The page must show the data and the options that the query uses.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("queries")
    void sameAsQuery(final String query) throws Exception {
        final Element example = readExamples().stream().filter(element -> query.equals(element.getAttribute("query"))).findFirst().orElseThrow();
        final Matcher matcher = Pattern.compile("stream-render\\(\"(\\w+)\", \\$config, doc\\(\"([a-z-]+\\.xml)\"\\)\\)")
                .matcher(Files.readString(InMemoryNodes.EXAMPLES.resolve(query)));
        assertTrue(matcher.find());
        assertEquals(matcher.group(1), example.getAttribute("chart"));
        assertEquals(matcher.group(2), example.getAttribute("data"));
        assertTrue(Files.exists(InMemoryNodes.EXAMPLES.resolve(matcher.group(2))));
    }

    @Test
    void allExamplesAreListedOnce() throws Exception {
        final List<String> queries = queries();
        try (final Stream<Path> files = Files.list(InMemoryNodes.EXAMPLES)) {
            final Set<String> expected = files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith("-advanced.xq")).collect(Collectors.toCollection(TreeSet::new));
            assertEquals(expected, new TreeSet<>(queries));
            assertEquals(expected.size(), queries.size());
        }
    }

    @Test
    void names() throws Exception {
        final List<String> names = readExamples().stream().map(example -> example.getAttribute("name")).toList();
        assertEquals(names.size(), new HashSet<>(names).size());
        assertEquals(names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList(), names, "The examples must be sorted by name");
        assertTrue(names.stream().noneMatch(String::isBlank));
    }

    private static List<String> queries() throws Exception {
        return readExamples().stream().map(example -> example.getAttribute("query")).toList();
    }

    private static List<Element> readExamples() throws Exception {
        return ChartOptionsTest.getElements(EXAMPLES, "example");
    }
}
