/*
 * SPDX-FileCopyrightText: 2014-2015 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.style;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.exist.xquery.XPathException;
import org.exist.xquery.modules.jfreechart.config.Colour;
import org.jfree.chart.plot.DefaultDrawingSupplier;

import java.awt.Color;
import java.awt.Paint;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A DrawingSupplier for (Multiple)PiePlots which prepends any supplied colors
 * to the default ones.
 *
 * @author Leif-Jöran Olsson (ljo@exist-db.org)
 */
public class PiePlotDrawingSupplier extends DefaultDrawingSupplier {

    private static final Logger logger = LogManager.getLogger(PiePlotDrawingSupplier.class);
    private final Paint[] paints;
    private int index;

    PiePlotDrawingSupplier() {
        paints = DefaultDrawingSupplier.DEFAULT_PAINT_SEQUENCE;
    }

    PiePlotDrawingSupplier(final List<String> sectionColors) {
        final List<Paint> list = new ArrayList<>();
        list.addAll(getPaintList(sectionColors));
        list.addAll(Arrays.asList(DefaultDrawingSupplier.DEFAULT_PAINT_SEQUENCE));
        final Paint[] newPaints = list.toArray(new Paint[0]);
        this.paints = newPaints;
    }

    @Override
    public Paint getNextPaint() {
        final Paint paint = paints[index % paints.length];
        index++;
        return paint;
    }

    public List<Paint> getPaintList(final List<String> colors) {
        final List<Paint> paints = new ArrayList<>();
        for (final String colorName : colors) {
            try {
                final Color color = Colour.getColor(colorName);
                // "null" is no color
                if (color != null) {
                    paints.add(color);
                }

            } catch (final XPathException e) {
                logger.warn(String.format("Invalid colour name or hex value specified for sectionColors: %s, default colour will be used instead.", colorName));
            }

        }
        return paints;
    }
}
