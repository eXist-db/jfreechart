/*
 * SPDX-FileCopyrightText: 2011 The eXist Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.render;

import org.apache.batik.dom.GenericDOMImplementation;
import org.apache.batik.svggen.SVGGraphics2D;
import org.apache.commons.io.output.ByteArrayOutputStream;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.jfree.chart.JFreeChart;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.DOMImplementation;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.awt.Rectangle;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

/**
 * SVG renderer
 *
 * @author Dannes Wessels (dannes@exist-db.org)
 */
public class SVGrenderer implements Renderer {

    @Override
    public void render(final JFreeChart chart, final Configuration config, final OutputStream os) throws IOException {

        final Rectangle bounds = new Rectangle(config.getImageWidth(), config.getImageHeight());

        // Get a DOMImplementation and create an XML document
        final DOMImplementation domImpl =
                GenericDOMImplementation.getDOMImplementation();
        final Document document = domImpl.createDocument(null, "svg", null);

        // Create an instance of the SVG Generator
        final SVGGraphics2D svgGenerator = new SVGGraphics2D(document);

        // draw the chart in the SVG generator
        chart.draw(svgGenerator, bounds);

        // browsers need the size and the view box to scale the image
        final Element root = svgGenerator.getRoot();
        root.setAttributeNS(null, "width", String.valueOf(bounds.width));
        root.setAttributeNS(null, "height", String.valueOf(bounds.height));
        root.setAttributeNS(null, "viewBox", "0 0 " + bounds.width + " " + bounds.height);

        final Writer out = new OutputStreamWriter(os, StandardCharsets.UTF_8);
        svgGenerator.stream(root, out, true /* use css */, false);
        os.flush();
        os.close();
    }

    @Override
    public String getContentType() {
        return ("image/svg+xml");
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
