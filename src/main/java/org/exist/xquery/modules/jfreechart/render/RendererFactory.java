/*
 * SPDX-FileCopyrightText: 2011-2015 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.render;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Renderer factory, defaults to PNG is anything fails.
 *
 * @author Dannes Wessels (dannes@exist-db.org)
 */
public class RendererFactory {

    private static final Logger LOG = LogManager.getLogger(RendererFactory.class);

    public static Renderer getRenderer(String type) {

        // Handle for created renderer
        Renderer retVal = null;

        // Catch for default, make Uppercase
        if (type == null) {
            type = "png";
        }
        type = type.toUpperCase();


        // Construct the object
        try {
            final String renderer = "org.exist.xquery.modules.jfreechart.render." + type + "renderer";
            final Class<?> clazz = Class.forName(renderer);
            final Object obj = clazz.getDeclaredConstructor().newInstance();

            if (obj instanceof Renderer) {
                retVal = (Renderer) obj;
            }


        } catch (final ReflectiveOperationException ex) {
            LOG.error(ex.getMessage());

        }

        // If no object was consructed, fallback to default.
        if (retVal == null) {
            LOG.debug("Fall back to default renderer");
            retVal = new PNGrenderer();
        }

        return retVal;
    }
}
