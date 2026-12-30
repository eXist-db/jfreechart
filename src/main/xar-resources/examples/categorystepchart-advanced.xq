xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The sales of each region, as a line with steps instead of slopes.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>CategoryStepChart</title>
        <orientation>Vertical</orientation>
        <categoryAxisLabel>Quarter</categoryAxisLabel>
        <valueAxisLabel>Sales</valueAxisLabel>
        <legend>true</legend>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>orange,blue,green</seriesColors>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
    </configuration>

return
    jfreechart:stream-render("CategoryStepChart", $config, doc("salesdata.xml"))
