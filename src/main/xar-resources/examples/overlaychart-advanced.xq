xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The rainfall as bars, with the temperature as a line on top.
 : Charts on top of each other.
 : Each one has its own range axis, unless it has "sharedRangeAxis": true().
 : There is a chart for each dataset of the CombinedDataset, in the same order, with its own configuration.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>OverlayChart</title>
        <legend>true</legend>
        <chart type="BarChart">
            <orientation>Vertical</orientation>
            <categoryAxisLabel>Month</categoryAxisLabel>
            <valueAxisLabel>Rainfall</valueAxisLabel>
            <seriesColors>lightblue</seriesColors>
            <rangeGridlinesVisible>true</rangeGridlinesVisible>
        </chart>
        <chart type="LineChart">
            <orientation>Vertical</orientation>
            <valueAxisLabel>Temperature</valueAxisLabel>
            <valueAxisColor>red</valueAxisColor>
            <seriesColors>red</seriesColors>
        </chart>
    </configuration>

return
    jfreechart:stream-render("OverlayChart", $config, doc("climatedata.xml"))
