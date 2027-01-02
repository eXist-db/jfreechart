/*
 * SPDX-FileCopyrightText: 2027 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.render;

import org.exist.xquery.modules.jfreechart.config.Configuration;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gives the ids of an SVG a prefix.
 *
 * <p>Batik uses the same ids in each SVG, such as clipPath1. With several charts in one HTML page, a chart would use the
 * clipping area or the gradient of another chart.</p>
 */
final class SvgIds {

    private static final Pattern REFERENCE = Pattern.compile("url\\(#([^)]+)\\)");

    private SvgIds() {
    }

    /**
     * Add the prefix to all ids, and to the references to these.
     *
     * @param root     The svg element.
     * @param svgIdPrefix The value of the option.
     */
    static void addPrefix(final Element root, final String svgIdPrefix) {
        final String prefix = createPrefix(root, svgIdPrefix) + "-";

        final Set<String> ids = new HashSet<>();
        forEachAttribute(root, attribute -> {
            if ("id".equals(attribute.getName())) {
                ids.add(attribute.getValue());
            }
        });

        forEachAttribute(root, attribute -> {
            final String value = attribute.getValue();
            if ("id".equals(attribute.getName())) {
                attribute.setValue(prefix + value);

            } else if ("href".equals(attribute.getLocalName())) {
                if (value.startsWith("#") && ids.contains(value.substring(1))) {
                    attribute.setValue("#" + prefix + value.substring(1));
                }

            } else if (value.contains("url(#")) {
                attribute.setValue(replaceReferences(value, prefix, ids));
            }
        });
    }

    private static String createPrefix(final Element root, final String svgIdPrefix) {
        switch (svgIdPrefix) {
            case Configuration.SVG_ID_PREFIX_CONTENT:
                return "chart-" + calculateHash(root);
            case Configuration.SVG_ID_PREFIX_RANDOM:
                return "chart-" + UUID.randomUUID().toString().substring(0, 8);
            default:
                return svgIdPrefix;
        }
    }

    private static String replaceReferences(final String value, final String prefix, final Set<String> ids) {
        final Matcher reference = REFERENCE.matcher(value);
        final StringBuffer result = new StringBuffer();
        while (reference.find()) {
            final String id = reference.group(1);
            reference.appendReplacement(result, Matcher.quoteReplacement("url(#" + (ids.contains(id) ? prefix : "") + id + ")"));
        }
        return reference.appendTail(result).toString();
    }

    /**
     * Calculate a short code, that is the same for charts with the same content.
     */
    private static String calculateHash(final Element root) {
        final MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (final NoSuchAlgorithmException ex) {
            // each Java version has this algorithm
            throw new IllegalStateException(ex);
        }
        updateHash(root, digest);
        final byte[] hash = digest.digest();
        return String.format(Locale.ROOT, "%02x%02x%02x%02x", hash[0], hash[1], hash[2], hash[3]);
    }

    private static void updateHash(final Node node, final MessageDigest digest) {
        updateHash(node.getNodeName(), digest);
        updateHash(node.getNodeValue() == null ? "" : node.getNodeValue(), digest);
        final NamedNodeMap attributes = node.getAttributes();
        for (int i = 0; attributes != null && i < attributes.getLength(); i++) {
            updateHash(attributes.item(i).getNodeName(), digest);
            updateHash(attributes.item(i).getNodeValue(), digest);
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            updateHash(child, digest);
        }
        updateHash("end", digest);
    }

    private static void updateHash(final String text, final MessageDigest digest) {
        digest.update(text.getBytes(StandardCharsets.UTF_8));
        // separates the texts
        digest.update((byte) 0);
    }

    private static void forEachAttribute(final Node node, final Consumer<Attr> action) {
        final NamedNodeMap attributes = node.getAttributes();
        for (int i = 0; attributes != null && i < attributes.getLength(); i++) {
            action.accept((Attr) attributes.item(i));
        }
        for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
            forEachAttribute(child, action);
        }
    }
}
