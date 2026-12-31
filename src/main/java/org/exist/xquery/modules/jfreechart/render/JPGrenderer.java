/*
 * SPDX-FileCopyrightText: 2011 The eXist Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.render;

import org.apache.commons.io.output.ByteArrayOutputStream;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.OutputStream;

/**
 * JPG renderer
 *
 * @author Dannes Wessels (dannes@exist-db.org)
 */
public class JPGrenderer implements Renderer {

    @Override
    public void render(final JFreeChart chart, final Configuration config, final OutputStream os) throws IOException {
        ChartUtils.writeChartAsJPEG(os, chart, config.getImageWidth(), config.getImageHeight());
    }

    @Override
    public String getContentType() {
        return ("image/jpeg");
    }

    @Override
    public @Nullable String getContentEncoding() {
        return null;
    }

    @Override
    public byte[] render(final JFreeChart chart, final Configuration config) throws IOException {
        final ByteArrayOutputStream os = new ByteArrayOutputStream();
        render(chart, config, os);
        return os.toByteArray();
    }
}
