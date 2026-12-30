xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The number of visitors for each hour of the week, as colored blocks.
 : Each block has the color of its Z value.
 : The seriesColors fade from the lowest to the highest value.
 : The valueAxisLabel is the label of the legend.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>HeatMapChart</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>Hour</domainAxisLabel>
        <rangeAxisLabel>Day</rangeAxisLabel>
        <valueAxisLabel>Visitors</valueAxisLabel>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
        <domainIntegerTickUnits>true</domainIntegerTickUnits>
        <rangeIntegerTickUnits>true</rangeIntegerTickUnits>
        <seriesColors>white,orange,red</seriesColors>
    </configuration>

return
    jfreechart:stream-render("HeatMapChart", $config, doc("heatmapdata.xml"))
