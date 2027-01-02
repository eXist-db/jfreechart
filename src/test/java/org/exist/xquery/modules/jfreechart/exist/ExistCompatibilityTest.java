/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.exist;

import org.exist.xquery.modules.jfreechart.JFreeCharting;
import org.exist.xquery.value.FunctionParameterSequenceType;
import org.exist.xquery.value.SequenceType;
import org.exist.xquery.value.Type;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * The build runs these tests with eXist-db 6 and 7.
 */
public class ExistCompatibilityTest {

    @Test
    public void typesOfTheFunctions() {
        final SequenceType[] parameters = JFreeCharting.signatures[0].getArgumentTypes();
        assertEquals("xs:string", Type.getTypeName(parameters[0].getPrimaryType()));
        assertEquals("map(*)", Type.getTypeName(parameters[1].getPrimaryType()));
        assertEquals("node()", Type.getTypeName(parameters[2].getPrimaryType()));
        assertEquals("configuration", ((FunctionParameterSequenceType) parameters[1]).getAttributeName());
        assertEquals("xs:base64Binary", Type.getTypeName(JFreeCharting.signatures[0].getReturnType().getPrimaryType()));
        assertEquals("empty-sequence()", Type.getTypeName(JFreeCharting.signatures[1].getReturnType().getPrimaryType()));
    }

    /**
     * The compiler does not report these: the wrong number of a type is used, or a method cannot be called.
     */
    @Test
    public void differencesAreOnlyUsedInOneClass() throws Exception {
        try (final Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            final List<Path> sources = files.filter(file -> file.toString().endsWith(".java")
                    && !file.endsWith("ExistCompatibility.java")).toList();
            assertFalse(sources.isEmpty());
            for (final Path source : sources) {
                final String code = Files.readString(source, StandardCharsets.UTF_8);
                assertFalse(source.toString(), code.contains("import org.exist.xquery.value.Type;"));
                assertFalse(source.toString(), code.contains("broker."));
            }
        }
    }
}
