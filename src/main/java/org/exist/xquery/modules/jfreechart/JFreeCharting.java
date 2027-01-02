/*
 * SPDX-FileCopyrightText: 2009-2015 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart;

import org.apache.commons.io.output.ByteArrayOutputStream;
import org.exist.dom.QName;
import org.exist.http.servlets.HttpResponseWrapper;
import org.exist.http.servlets.ResponseWrapper;
import org.exist.xquery.Cardinality;
import org.exist.xquery.ErrorCodes;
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
import org.exist.xquery.value.FunctionReturnSequenceType;
import org.exist.xquery.value.NodeValue;
import org.exist.xquery.value.Sequence;
import org.exist.xquery.value.SequenceType;
import org.jfree.chart.JFreeChart;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.IOException;
import java.io.OutputStream;


/**
 * JFreechart extension functions.
 *
 * @author Dannes Wessels (dizzzz@exist-db.org)
 * @author Andrzej Taramina (andrzej@chaeron.com)
 * @author Leif-Jöran Olsson (ljo@exist-db.org)
 */
public class JFreeCharting extends StrictResponseFunction {

    private static final String function1Txt =
            "Render chart using JFreechart. Check documentation on " +
                    "http://www.jfree.org/jfreechart/ for details about chart types, " +
                    "parameters and data structures.";

    private static final String function2Txt = function1Txt +
            " Output is directly streamed into the servlet output stream.";

    private static final String chartText = "The type of chart to render.  Supported chart types: " + JFreeChartFactory.CHART_TYPES;
    private static final String dataText = "The dataset for the chart type, supplied as JFreechart XML.";
    // see wiki? /ljo
    private static final String parametersText = "The configuration for the chart, for example: " +
            "map { \"title\": \"Sales\", \"width\": 700, \"legend\": true(), \"seriesColors\": (\"orange\", \"blue\") }.  " +
            "The sectionColors of a pie are a map with the name and the color of each section.  " +
            "Combined charts need \"charts\": a sequence with a map for each of the datasets.  These maps have the type of the chart, " +
            "optionally a weight (relative size) and sharedRangeAxis (true() or false(), for the OverlayChart), and the parameters of the chart.  " +
            "Markers are a map with a value, or a from and a to, and optionally a label and a color.  " +
            "Supported parameters: " +
            "imageType (svgz, svg, png or jpg; default svgz) width height title subtitle fontFamily titleFontSize labelFontSize " +
            "tickLabelFontSize legendFontSize itemLabelFontSize titleColor textColor orientation legend legendPosition " +
            "chartBackgroundColor plotBackgroundColor padding borderVisible borderColor outlineVisible outlineColor foregroundAlpha " +
            "tooltips urls categoryAxisLabel valueAxisLabel timeAxisLabel domainAxisLabel rangeAxisLabel categoryAxisColor " +
            "timeAxisColor valueAxisColor domainAxisColor rangeAxisColor domainAxisVisible rangeAxisVisible domainInverted " +
            "rangeInverted domainLogarithmic rangeLogarithmic domainLowerBound domainUpperBound rangeLowerBound rangeUpperBound " +
            "timeLowerBound timeUpperBound domainLowerMargin domainUpperMargin rangeLowerMargin rangeUpperMargin " +
            "domainAutoRangeIncludesZero rangeAutoRangeIncludesZero domainTickUnit rangeTickUnit domainIntegerTickUnits " +
            "rangeIntegerTickUnits domainNumberFormat rangeNumberFormat dateFormat timeZone domainVerticalTickLabels " +
            "categoryLabelPositions domainGridlinesVisible rangeGridlinesVisible gridlineColor domainZeroBaselineVisible " +
            "rangeZeroBaselineVisible domainMarkers rangeMarkers useDomainNumberAxis useDomainSymbolAxis useRangeSymbolAxis " +
            "domainGridbandsVisible rangeGridbandsVisible domainCyclePeriod seriesColors lineWidth lineStyles linesVisible " +
            "shapesVisible onlyShape itemLabelsVisible itemLabelFormat itemLabelNumberFormat categoryItemLabelGeneratorClass " +
            "categoryItemLabelGeneratorParameter categoryItemLabelGeneratorNumberFormat barWidth barMargin categoryMargin " +
            "maximumBarWidth barOutlinesVisible stackedAsPercentages useYInterval dotWidth dotHeight histogramBins sectionColors " +
            "sectionColorsDelimiter pieLabelsVisible pieSectionLabel pieSectionNumberFormat pieSectionPercentFormat " +
            "pieExplodedSections pieStartAngle pieSectionOutlinesVisible pieShadowColor ringSectionDepth tableOrder ";

    public static final FunctionSignature[] signatures = {

            new FunctionSignature(
                    new QName("render", JFreeChartModule.NAMESPACE_URI, JFreeChartModule.PREFIX),
                    function1Txt,
                    new SequenceType[]{
                            new FunctionParameterSequenceType("chart-type", ExistCompatibility.STRING, Cardinality.EXACTLY_ONE, chartText),
                            new FunctionParameterSequenceType("configuration", ExistCompatibility.MAP, Cardinality.EXACTLY_ONE, parametersText),
                            new FunctionParameterSequenceType("data", ExistCompatibility.NODE, Cardinality.EXACTLY_ONE,
                                    dataText)
                    },
                    new FunctionReturnSequenceType(ExistCompatibility.BASE64_BINARY, Cardinality.ZERO_OR_ONE, "the generated image")
            ),

            new FunctionSignature(
                    new QName("stream-render", JFreeChartModule.NAMESPACE_URI, JFreeChartModule.PREFIX),
                    function2Txt,
                    new SequenceType[]{
                            new FunctionParameterSequenceType("chart-type", ExistCompatibility.STRING, Cardinality.EXACTLY_ONE, chartText),
                            new FunctionParameterSequenceType("configuration", ExistCompatibility.MAP, Cardinality.EXACTLY_ONE, parametersText),
                            new FunctionParameterSequenceType("data", ExistCompatibility.NODE, Cardinality.EXACTLY_ONE,
                                    dataText)
                    },
                    new SequenceType(ExistCompatibility.EMPTY_SEQUENCE, Cardinality.EMPTY_SEQUENCE)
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
            // Get chart type
            final String chartType = args[0].getStringValue();

            final Configuration config = new Configuration();
            final Renderer renderer;
            final ByteArrayOutputStream image;
            try {
                // Get configuration
                config.parse(MapReader.read((AbstractMapType) args[1].itemAt(0)));
                JFreeChartFactory.verifyAvailable(chartType, config);
                renderer = RendererFactory.getRenderer(config.getImageType());

                // Get chart
                // read the data directly from the node
                final XMLStreamReader reader = NodeReader.open(context.getBroker(), (NodeValue) args[2].itemAt(0));
                final JFreeChart chart = JFreeChartFactory.createJFreeChart(chartType, config, reader);

                // render the image completely before anything is written to the response, because this can fail too
                image = renderer.render(chart, config);

            } catch (final IllegalArgumentException ex) {
                throw new XPathException(this, ex.getMessage());

            } catch (final RuntimeException ex) {
                // JFreeChart does not check all combinations of data and options
                LOG.error("Unable to create a {}", chartType, ex);
                throw new XPathException(this, "Unable to create the " + chartType + " with this configuration and data: " + ex);
            }

            // Render output
            if (isCalledAs("render")) {
                return BinaryValueFromInputStream.getInstance(context, new Base64BinaryValueType(), image.toInputStream(), this);

            } else {

                if (!(response instanceof HttpResponseWrapper)) {
                    throw (new XPathException(this, ErrorCodes.XPDY0002, signatures[1] + " can only be used within the EXistServlet or XQueryServlet"));
                }

                writeToResponseWrapper(response, image, renderer);
            }


        } catch (final XPathException ex) {
            LOG.error(ex);
            throw ex;

        } catch (final IOException | XMLStreamException ex) {
            LOG.error(ex);
            throw new XPathException(this, ex.getMessage());
        }

        return Sequence.EMPTY_SEQUENCE;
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
