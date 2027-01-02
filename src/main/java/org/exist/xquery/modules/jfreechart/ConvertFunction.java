/*
 * SPDX-FileCopyrightText: 2027 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.exist.dom.QName;
import org.exist.xquery.BasicFunction;
import org.exist.xquery.FunctionSignature;
import org.exist.xquery.XPathException;
import org.exist.xquery.XQueryContext;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.exist.ExistCompatibility;
import org.exist.xquery.modules.jfreechart.exist.NodeWriter;
import org.exist.xquery.modules.jfreechart.render.SVGrenderer;
import org.exist.xquery.value.Sequence;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import static org.exist.xquery.FunctionDSL.functionSignature;
import static org.exist.xquery.FunctionDSL.returns;

/**
 * Converts chart data to an SVG document, that a query can use like any other XML document.
 *
 * <p>The other functions need an HTTP response, this one does not.</p>
 *
 * <p>How the document is created, and why:</p>
 * <ul>
 *     <li>Batik draws the chart as a tree of nodes, and {@link NodeWriter} copies these to nodes of eXist-db. The
 *     alternative is to parse the text that {@link SVGrenderer#render} writes. That takes an extra step, and this text has a
 *     document type: a parser then downloads its definition from w3.org, and adds the default attributes of it.</li>
 *     <li>The copy uses the classes that eXist-db has for this, which are the same in versions 6 and 7.</li>
 *     <li>The steps that Batik only does when it writes text, for the styles and the namespaces, are done on the nodes. So
 *     the chart looks the same as an image of the other functions.</li>
 *     <li>The ids get their prefix after drawing. Batik can create other ids itself, but not for all elements, and a prefix
 *     that is calculated from the content needs the complete chart.</li>
 * </ul>
 */
public class ConvertFunction extends BasicFunction {

    public static final FunctionSignature FUNCTION_SIGNATURE = functionSignature(
            new QName("convert", JFreeChartModule.NAMESPACE_URI, JFreeChartModule.PREFIX),
            "Convert the data to a chart, as an SVG document in memory. The imageType of the configuration is not used.",
            returns(ExistCompatibility.DOCUMENT, "the SVG document"),
            JFreeCharting.PARAMETERS
    );

    public ConvertFunction(final XQueryContext context, final FunctionSignature signature) {
        super(context, signature);
    }

    @Override
    public Sequence eval(final Sequence[] args, final Sequence contextSequence) throws XPathException {
        final Configuration config = new Configuration();
        final Element svg = JFreeCharting.createChart(this, context, args, config, chart -> SVGrenderer.createStyledSvg(chart, config));
        try {
            return NodeWriter.toDocument(context, svg);
        } catch (final SAXException ex) {
            LOG.error(ex);
            throw new XPathException(this, "Unable to create the SVG document: " + ex.getMessage());
        }
    }
}
