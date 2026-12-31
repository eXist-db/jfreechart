/*
 * SPDX-FileCopyrightText: 2011-2015 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.render;

import org.exist.xquery.modules.jfreechart.config.Configuration;

import java.util.Locale;

/**
 * Renderer factory, defaults to compressed SVG when no type is specified.
 *
 * @author Dannes Wessels (dannes@exist-db.org)
 */
public class RendererFactory {

    /**
     * Get the renderer for an image type.
     *
     * @param type Image type, not case sensitive. NULL for the default.
     * @return Renderer for the image type.
     * @throws IllegalArgumentException The image type is not supported.
     */
    public static Renderer getRenderer(final String type) {
        if (type == null) {
            return getRenderer(Configuration.DEFAULT_IMAGE_TYPE);
        }
        switch (type.toLowerCase(Locale.ROOT)) {
            case "png":
                return new PNGrenderer();
            case "jpg":
                return new JPGrenderer();
            case "svg":
                return new SVGrenderer();
            case "svgz":
                return new SVGZrenderer();
            default:
                throw new IllegalArgumentException("Unknown image type '" + type + "'. Supported image types: png jpg svg svgz.");
        }
    }
}
