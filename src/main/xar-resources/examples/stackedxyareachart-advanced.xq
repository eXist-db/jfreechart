xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The total power of three sources during the day, as stacked areas.
 : The Y values with the same X are stacked.
 : An X value can be used once in each of the series.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>StackedXYAreaChart</title>
        <domainAxisLabel>Hour</domainAxisLabel>
        <rangeAxisLabel>Power</rangeAxisLabel>
        <orientation>Vertical</orientation>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>orange,blue,gray</seriesColors>
    </configuration>

return
    jfreechart:stream-render("StackedXYAreaChart", $config, doc("stackedxydata.xml"))
