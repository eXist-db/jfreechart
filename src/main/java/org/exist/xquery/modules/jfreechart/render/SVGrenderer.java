/*
 * SPDX-FileCopyrightText: 2011 The eXist Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.render;

import org.apache.batik.dom.GenericDOMImplementation;
import org.apache.batik.svggen.SVGCSSStyler;
import org.apache.batik.svggen.SVGGraphics2D;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.jfree.chart.JFreeChart;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.DOMImplementation;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.XMLConstants;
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

    private static final String XLINK_NAMESPACE = "http://www.w3.org/1999/xlink";

    @Override
    public void render(final JFreeChart chart, final Configuration config, final OutputStream os) throws IOException {
        final SVGGraphics2D svgGenerator = draw(chart, config);
        final Writer out = new OutputStreamWriter(os, StandardCharsets.UTF_8);
        svgGenerator.stream(createRoot(svgGenerator, config), out, true /* use css */, false);
        os.flush();
        os.close();
    }

    /**
     * Create the same SVG as {@link #render}, as nodes instead of text. The ids have a prefix, so that several charts can
     * be used in one HTML page.
     *
     * @param chart  The jfreechart
     * @param config Chart configuration
     * @return The svg element
     */
    public static Element createStyledSvg(final JFreeChart chart, final Configuration config) {
        final Element root = createRoot(draw(chart, config), config);
        // Batik only does this when it writes the text
        root.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:xlink", XLINK_NAMESPACE);
        SVGCSSStyler.style(root);
        SvgIds.addPrefix(root, config.getSvgIdPrefix());
        return root;
    }

    private static SVGGraphics2D draw(final JFreeChart chart, final Configuration config) {
        final Rectangle bounds = new Rectangle(config.getImageWidth(), config.getImageHeight());

        // Get a DOMImplementation and create an XML document
        final DOMImplementation domImpl =
                GenericDOMImplementation.getDOMImplementation();
        final Document document = domImpl.createDocument(null, "svg", null);

        // Create an instance of the SVG Generator
        final SVGGraphics2D svgGenerator = new SVGGraphics2D(document);

        // draw the chart in the SVG generator
        chart.draw(svgGenerator, bounds);
        return svgGenerator;
    }

    /**
     * Get the svg element. This can be done only once, because it moves the nodes of the chart to this element.
     */
    private static Element createRoot(final SVGGraphics2D svgGenerator, final Configuration config) {
        // browsers need the size and the view box to scale the image
        final Element root = svgGenerator.getRoot();
        root.setAttributeNS(null, "width", String.valueOf(config.getImageWidth()));
        root.setAttributeNS(null, "height", String.valueOf(config.getImageHeight()));
        root.setAttributeNS(null, "viewBox", "0 0 " + config.getImageWidth() + " " + config.getImageHeight());
        return root;
    }

    @Override
    public String getContentType() {
        return ("image/svg+xml");
    }

    @Override
    public @Nullable String getContentEncoding() {
        return null;
    }
}
