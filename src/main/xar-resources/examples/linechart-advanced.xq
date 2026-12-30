xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The sales of each region, as lines.
 : A line for each of the series.
 : Use the XYLineChart when the X values are numbers.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>LineChart</title>
        <orientation>Vertical</orientation>
        <categoryAxisLabel>Quarter</categoryAxisLabel>
        <valueAxisLabel>Sales</valueAxisLabel>
        <legend>true</legend>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>orange,blue,green</seriesColors>
    </configuration>

return
    jfreechart:stream-render("LineChart", $config, doc("salesdata.xml"))
