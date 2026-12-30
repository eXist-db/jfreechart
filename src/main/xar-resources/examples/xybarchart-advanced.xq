xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The number of visitors for each hour, as bars.
 : A bar chart with numbers instead of keys.
 : The bars have a width of 1.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>XYBarChart</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>Hour</domainAxisLabel>
        <rangeAxisLabel>Visitors</rangeAxisLabel>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <domainIntegerTickUnits>true</domainIntegerTickUnits>
        <seriesColors>blue</seriesColors>
    </configuration>

return
    jfreechart:stream-render("XYBarChart", $config, doc("xybardata.xml"))
