/*
 * SPDX-FileCopyrightText: 2009-2015 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.apache.commons.io.output.ByteArrayOutputStream;
import org.exist.dom.QName;
import org.exist.http.servlets.HttpResponseWrapper;
import org.exist.http.servlets.ResponseWrapper;
import org.exist.xquery.ErrorCodes;
import org.exist.xquery.Expression;
import org.exist.xquery.FunctionSignature;
import org.exist.xquery.XPathException;
import org.exist.xquery.XQueryContext;
import org.exist.xquery.functions.map.AbstractMapType;
import org.exist.xquery.functions.response.StrictResponseFunction;
import org.exist.xquery.modules.jfreechart.chart.JFreeChartFactory;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.exist.xquery.modules.jfreechart.exist.ExistCompatibility;
import org.exist.xquery.modules.jfreechart.exist.MapReader;
import org.exist.xquery.modules.jfreechart.exist.NodeReader;
import org.exist.xquery.modules.jfreechart.render.Renderer;
import org.exist.xquery.modules.jfreechart.render.RendererFactory;
import org.exist.xquery.value.Base64BinaryValueType;
import org.exist.xquery.value.BinaryValueFromInputStream;
import org.exist.xquery.value.FunctionParameterSequenceType;
import org.exist.xquery.value.NodeValue;
import org.exist.xquery.value.Sequence;
import org.jfree.chart.JFreeChart;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.IOException;
import java.io.OutputStream;

import static org.exist.xquery.FunctionDSL.functionSignature;
import static org.exist.xquery.FunctionDSL.param;
import static org.exist.xquery.FunctionDSL.params;
import static org.exist.xquery.FunctionDSL.returnsNothing;
import static org.exist.xquery.FunctionDSL.returnsOpt;

/**
 * JFreechart extension functions.
 *
 * @author Dannes Wessels (dizzzz@exist-db.org)
 * @author Andrzej Taramina (andrzej@chaeron.com)
 * @author Leif-Jöran Olsson (ljo@exist-db.org)
 */
public class JFreeCharting extends StrictResponseFunction {

    private static final String FUNCTION_1_TXT =
            "Render chart using JFreechart. Check documentation on " +
                    "http://www.jfree.org/jfreechart/ for details about chart types, " +
                    "parameters and data structures.";

    private static final String FUNCTION_2_TXT = FUNCTION_1_TXT +
            " Output is directly streamed into the servlet output stream.";

    private static final String CHART_TEXT = "The type of chart to render. See demo app for supported chart types.";
    private static final String DATA_TEXT = "The XML dataset for the chart. See demo app for file formats.";
    private static final String PARAMETERS_TEXT = "The configuration for the chart as map. See demo app for details.";

    static final FunctionParameterSequenceType[] PARAMETERS = params(
            param("chart-type", ExistCompatibility.STRING, CHART_TEXT),
            param("configuration", ExistCompatibility.MAP, PARAMETERS_TEXT),
            param("data", ExistCompatibility.NODE, DATA_TEXT)
    );

    public static final FunctionSignature[] FUNCTION_SIGNATURES = {
            functionSignature(
                    new QName("render", JFreeChartModule.NAMESPACE_URI, JFreeChartModule.PREFIX),
                    FUNCTION_1_TXT,
                    returnsOpt(ExistCompatibility.BASE64_BINARY, "the generated image"),
                    PARAMETERS
            ),
            functionSignature(
                    new QName("stream-render", JFreeChartModule.NAMESPACE_URI, JFreeChartModule.PREFIX),
                    FUNCTION_2_TXT,
                    returnsNothing(),
                    PARAMETERS
            )
    };

    public JFreeCharting(final XQueryContext context, final FunctionSignature signature) {
        super(context, signature);
    }

    @Override
    public Sequence eval(final Sequence[] args, final ResponseWrapper response) throws XPathException {

        // without configuration or data there is no chart
        if (args[1].isEmpty() || args[2].isEmpty()) {
            return Sequence.EMPTY_SEQUENCE;
        }

        try {
            // render the image completely before anything is written to the response, because this can fail too
            final Configuration config = new Configuration();
            final ByteArrayOutputStream image = createChart(this, context, args, config,
                    chart -> RendererFactory.getRenderer(config.getImageType()).render(chart, config));

            // Render output
            if (isCalledAs("render")) {
                return BinaryValueFromInputStream.getInstance(context, new Base64BinaryValueType(), image.toInputStream(), this);

            } else {

                if (!(response instanceof HttpResponseWrapper)) {
                    throw (new XPathException(this, ErrorCodes.XPDY0002, FUNCTION_SIGNATURES[1] + " can only be used within the EXistServlet or XQueryServlet"));
                }

                writeToResponseWrapper(response, image, RendererFactory.getRenderer(config.getImageType()));
            }


        } catch (final XPathException ex) {
            LOG.error(ex);
            throw ex;
        }

        return Sequence.EMPTY_SEQUENCE;
    }

    /**
     * Create a chart from the arguments of a function, and its output.
     *
     * @param function The function that is called, for the errors.
     * @param context  Context of the query.
     * @param args     The arguments, see {@link #PARAMETERS}.
     * @param config   A new configuration, that gets the options of the arguments.
     * @param output   Creates the output from the chart. This is a part of this method, because JFreeChart finds some
     *                 errors when it draws the chart.
     * @throws XPathException The arguments are wrong, or are not possible for this chart type.
     */
    static <T> T createChart(final Expression function, final XQueryContext context, final Sequence[] args,
                             final Configuration config, final ChartOutput<T> output) throws XPathException {
        final String chartType = args[0].getStringValue();
        try {
            config.parse(MapReader.read((AbstractMapType) args[1].itemAt(0)));
            JFreeChartFactory.verifyAvailable(chartType, config);

            // read the data directly from the node
            final XMLStreamReader reader = NodeReader.open(context.getBroker(), (NodeValue) args[2].itemAt(0));
            return output.create(JFreeChartFactory.createJFreeChart(chartType, config, reader));

        } catch (final IllegalArgumentException | IOException | XMLStreamException ex) {
            throw new XPathException(function, ex.getMessage());

        } catch (final RuntimeException ex) {
            // JFreeChart does not check all combinations of data and options
            LOG.error("Unable to create a {}", chartType, ex);
            throw new XPathException(function, "Unable to create the " + chartType + " with this configuration and data: " + ex);
        }
    }

    @FunctionalInterface
    interface ChartOutput<T> {
        T create(JFreeChart chart) throws IOException;
    }

    /**
     * Writes the rendered image to the response.
     *
     * @throws XPathException Thrown when an IO exception is thrown.
     */
    private void writeToResponseWrapper(final ResponseWrapper response, final ByteArrayOutputStream image, final Renderer renderer)
            throws XPathException {

        response.setContentType(renderer.getContentType());

        final String contentEncoding = renderer.getContentEncoding();
        if (contentEncoding != null) {
            response.setHeader("Content-Encoding", contentEncoding);
        }

        try (final OutputStream os = response.getOutputStream()) {
            image.writeTo(os);

        } catch (final IOException ex) {
            LOG.error(ex);
            throw new XPathException(this, "IO issue while serializing image. " + ex.getMessage());

        }

    }

}
