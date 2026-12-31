/*
 * SPDX-FileCopyrightText: 2011 The eXist Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.render;

import org.apache.commons.io.output.ByteArrayOutputStream;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.jfree.chart.JFreeChart;

import java.io.IOException;
import java.io.OutputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Compressed SVG renderer
 *
 * @author Dannes Wessels (dannes@exist-db.org)
 */
public class SVGZrenderer extends SVGrenderer {

    @Override
    public void render(final JFreeChart chart, final Configuration config, final OutputStream os) throws IOException {
        super.render(chart, config, new GZIPOutputStream(os));
    }

    @Override
    public String getContentType() {
        return super.getContentType();
    }

    @Override
    public String getContentEncoding() {
        return ("gzip");
    }

    @Override
    public byte[] render(final JFreeChart chart, final Configuration config) throws IOException {
        final ByteArrayOutputStream os = new ByteArrayOutputStream();
        render(chart, config, os);
        return os.toByteArray();
    }
}
