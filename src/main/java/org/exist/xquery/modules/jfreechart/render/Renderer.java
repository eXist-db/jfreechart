/*
 * SPDX-FileCopyrightText: 2011 The eXist Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.render;

import org.apache.commons.io.output.ByteArrayOutputStream;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.jfree.chart.JFreeChart;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Renderer interface.
 *
 * @author Dannes Wessels (dannes@exist-db.org)
 */
public interface Renderer {

    /**
     * Render chart to outputstream.
     *
     * @param chart  The jfreechart
     * @param config Chart configuration
     * @param os     The Outputstream
     * @throws IOException Thrown when something bad happens
     */
    void render(JFreeChart chart, Configuration config, OutputStream os) throws IOException;

    /**
     * Render the complete chart in memory.
     *
     * @param chart  The jfreechart
     * @param config Chart configuration
     * @return The rendered image
     * @throws IOException Thrown when something bad happens
     */
    default ByteArrayOutputStream render(final JFreeChart chart, final Configuration config) throws IOException {
        final ByteArrayOutputStream os = new ByteArrayOutputStream();
        render(chart, config, os);
        return os;
    }

    /**
     * Get the Content type of the rendered image (mimetype).
     *
     * @return Content type of in=mage
     */
    String getContentType();

    /**
     * Get content encoding of image.
     *
     * @return Normally returns null, or gzip when result is gzip-ped.
     */
    @Nullable String getContentEncoding();

}
