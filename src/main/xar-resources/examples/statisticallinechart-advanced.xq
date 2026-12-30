xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The average growth for each week, as lines with a margin.
 : Each Value has a Deviation, that is shown as a margin on both sides of the value.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>StatisticalLineChart</title>
        <orientation>Vertical</orientation>
        <categoryAxisLabel>Period</categoryAxisLabel>
        <valueAxisLabel>Growth</valueAxisLabel>
        <legend>true</legend>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
        <seriesColors>red,blue</seriesColors>
    </configuration>

return
    jfreechart:stream-render("StatisticalLineChart", $config, doc("statisticaldata.xml"))
