/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.exist;

import org.exist.xquery.modules.jfreechart.ConvertFunction;
import org.exist.xquery.modules.jfreechart.JFreeCharting;
import org.exist.xquery.value.FunctionParameterSequenceType;
import org.exist.xquery.value.SequenceType;
import org.exist.xquery.value.Type;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * The build runs these tests with eXist-db 6 and 7.
 */
class ExistCompatibilityTest {

    @Test
    void typesOfTheFunctions() {
        final SequenceType[] parameters = JFreeCharting.FUNCTION_SIGNATURES[0].getArgumentTypes();
        assertEquals("xs:string", Type.getTypeName(parameters[0].getPrimaryType()));
        assertEquals("map(*)", Type.getTypeName(parameters[1].getPrimaryType()));
        assertEquals("node()", Type.getTypeName(parameters[2].getPrimaryType()));
        assertEquals("configuration", ((FunctionParameterSequenceType) parameters[1]).getAttributeName());
        assertEquals("xs:base64Binary", Type.getTypeName(JFreeCharting.FUNCTION_SIGNATURES[0].getReturnType().getPrimaryType()));
        assertEquals("empty-sequence()", Type.getTypeName(JFreeCharting.FUNCTION_SIGNATURES[1].getReturnType().getPrimaryType()));
        assertEquals("document-node()", Type.getTypeName(ConvertFunction.FUNCTION_SIGNATURE.getReturnType().getPrimaryType()));
    }

    /**
     * The compiler does not report these: the wrong number of a type is used, or a method cannot be called.
     */
    @Test
    void differencesAreOnlyUsedInOneClass() throws Exception {
        try (final Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            final List<Path> sources = files.filter(file -> file.toString().endsWith(".java")
                    && !file.endsWith("ExistCompatibility.java")).toList();
            assertFalse(sources.isEmpty());
            for (final Path source : sources) {
                final String code = Files.readString(source, StandardCharsets.UTF_8);
                assertFalse(code.contains("import org.exist.xquery.value.Type;"), source.toString());
                assertFalse(code.contains("broker."), source.toString());
            }
        }
    }
}
