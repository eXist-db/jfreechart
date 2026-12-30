xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : All scores of two groups in each season, as points.
 : Uses the same data as the BoxAndWhiskerChart, but shows each of the values.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>CategoryScatterPlot</title>
        <orientation>Vertical</orientation>
        <categoryAxisLabel>Season</categoryAxisLabel>
        <valueAxisLabel>Score</valueAxisLabel>
        <legend>true</legend>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
        <seriesColors>orange,green</seriesColors>
    </configuration>

return
    jfreechart:stream-render("CategoryScatterPlot", $config, doc("boxandwhiskerdata.xml"))
