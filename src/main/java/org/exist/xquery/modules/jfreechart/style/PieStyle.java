/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.style;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.config.Colour;
import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.MultiplePiePlot;
import org.jfree.chart.plot.PiePlot;

import java.text.DecimalFormat;
import java.text.MessageFormat;
import java.util.List;

/**
 * Applies the options for the labels and the colors of the sections of a pie.
 */
public final class PieStyle {

    private static final Logger LOGGER = LogManager.getLogger(PieStyle.class);

    private PieStyle() {
    }

    public static void setPieChartParameters(final JFreeChart chart, final Configuration config) {
        PlotStyle.setPlotAndNumberAxisParameters(chart, config);
        setPieSectionLabel(chart, config);
        setSectionColors(chart, config);
    }

    private static void setPieSectionLabel(final JFreeChart chart, final Configuration config) {
        final String pieSectionLabel = config.getPieSectionLabel();
        final String pieSectionNumberFormat = config.getPieSectionNumberFormat();
        final String pieSectionPercentFormat = config.getPieSectionPercentFormat();
        if (pieSectionLabel != null) {
            if (chart.getPlot() instanceof MultiplePiePlot) {
                ((PiePlot<?>) ((MultiplePiePlot) chart.getPlot()).getPieChart().getPlot()).setLabelGenerator(new StandardPieSectionLabelGenerator(pieSectionLabel, new DecimalFormat(pieSectionNumberFormat), new DecimalFormat(pieSectionPercentFormat)));
            } else {
                ((PiePlot<?>) chart.getPlot()).setLabelGenerator(new StandardPieSectionLabelGenerator(pieSectionLabel, new DecimalFormat(pieSectionNumberFormat), new DecimalFormat(pieSectionPercentFormat)));
            }
        }
    }

    private static void setSectionColors(final JFreeChart chart, final Configuration config) {
        final List<String> sectionColors = config.getSectionColors();

        if (chart.getPlot() instanceof MultiplePiePlot) {
            if (!config.getSectionColorsByName().isEmpty()) {
                throw new IllegalArgumentException("The sectionColors of a MultiplePieChart must be a list of colors, without names.");
            }
            if (!sectionColors.isEmpty()) {
                chart.getPlot().setDrawingSupplier(new PiePlotDrawingSupplier(sectionColors));
            }

        } else {
            final PiePlot plot = (PiePlot) chart.getPlot();
            config.getSectionColorsByName().forEach((name, color) -> setSectionColor(plot, name, color));

            // a list has a name and a color for each section
            for (int i = 0; i < sectionColors.size(); i += 2) {
                setSectionColor(plot, sectionColors.get(i), i + 1 < sectionColors.size() ? sectionColors.get(i + 1) : "");
            }
        }
    }

    private static void setSectionColor(final PiePlot plot, final String sectionName, final String colorName) {
        try {
            plot.setSectionPaint(sectionName, Colour.getColor(colorName));
        } catch (final XPathException e) {
            LOGGER.warn(MessageFormat.format("Invalid colour name or hex value specified for "
                    + "SectionColors: {0}, default colour will be used instead. "
                    + "Section Name: {1}", colorName, sectionName));
        }
    }
}
