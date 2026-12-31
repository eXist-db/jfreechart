/*
 * SPDX-FileCopyrightText: 2026 The eXist-db Project
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.xquery.modules.jfreechart.data;

import org.jfree.data.KeyToGroupMap;
import org.jfree.data.category.DefaultCategoryDataset;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * A dataset with series that belong to a group.
 */
public final class GroupedCategoryDataset extends DefaultCategoryDataset {

    private final Map<String, String> groups = new LinkedHashMap<>();

    void setGroup(final String series, final String group) {
        groups.put(series, group);
    }

    public List<String> getGroups() {
        return groups.values().stream().distinct().collect(Collectors.toList());
    }

    public KeyToGroupMap createGroupMap() {
        // the order of the groups starts with the default one
        final KeyToGroupMap map = groups.isEmpty() ? new KeyToGroupMap() : new KeyToGroupMap(getGroups().get(0));
        groups.forEach(map::mapKeyToGroup);
        return map;
    }
}
