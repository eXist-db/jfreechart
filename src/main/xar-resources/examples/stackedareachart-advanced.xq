xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The total sales of all regions, as stacked areas.
 : The values of the series are added up for each of the keys.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>StackedAreaChart</title>
        <orientation>Vertical</orientation>
        <categoryAxisLabel>Quarter</categoryAxisLabel>
        <valueAxisLabel>Sales</valueAxisLabel>
        <legend>true</legend>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>orange,blue,green</seriesColors>
    </configuration>

return
    jfreechart:stream-render("StackedAreaChart", $config, doc("salesdata.xml"))
