/*
 * SPDX-FileCopyrightText: 2027 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.config;

import org.exist.xquery.modules.jfreechart.InMemoryNodes;
import org.junit.Test;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Verifies examples.xml, the list of charts on the page of the example application.
 */
public class ExamplesTest {

    private static final Path EXAMPLES = Path.of("src/main/xar-resources/examples.xml");

    /**
     * The page must show the data and the options that the query uses.
     */
    @Test
    public void sameAsQuery() throws Exception {
        final Pattern call = Pattern.compile("stream-render\\(\"(\\w+)\", \\$config, doc\\(\"([a-z-]+\\.xml)\"\\)\\)");
        for (final Element example : readExamples()) {
            final String query = example.getAttribute("query");
            final Matcher matcher = call.matcher(Files.readString(InMemoryNodes.EXAMPLES.resolve(query)));
            assertTrue(query, matcher.find());
            assertEquals(query, matcher.group(1), example.getAttribute("chart"));
            assertEquals(query, matcher.group(2), example.getAttribute("data"));
            assertTrue(query, Files.exists(InMemoryNodes.EXAMPLES.resolve(matcher.group(2))));
        }
    }

    @Test
    public void allExamplesAreListedOnce() throws Exception {
        final List<String> queries = readExamples().stream().map(example -> example.getAttribute("query")).toList();
        try (final Stream<Path> files = Files.list(InMemoryNodes.EXAMPLES)) {
            final Set<String> expected = files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith("-advanced.xq")).collect(Collectors.toCollection(TreeSet::new));
            assertEquals(expected, new TreeSet<>(queries));
            assertEquals(expected.size(), queries.size());
        }
    }

    @Test
    public void names() throws Exception {
        final List<String> names = readExamples().stream().map(example -> example.getAttribute("name")).toList();
        assertEquals(names.size(), new HashSet<>(names).size());
        assertEquals("The examples must be sorted by name", names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList(), names);
        assertTrue(names.stream().noneMatch(String::isBlank));
    }

    private static List<Element> readExamples() throws Exception {
        return ChartOptionsTest.getElements(EXAMPLES, "example");
    }
}
