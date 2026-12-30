xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The sales for each quarter next to the average for each year.
 : Charts next to each other, with the same range axis.
 : There is a chart for each dataset of the CombinedDataset, in the same order, with its own configuration.
 : The weight is the size compared to the other charts.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>CombinedRangeChart</title>
        <legend>true</legend>
        <chart type="BarChart" weight="2">
            <orientation>Vertical</orientation>
            <categoryAxisLabel>Quarter</categoryAxisLabel>
            <valueAxisLabel>Sales</valueAxisLabel>
            <seriesColors>orange,blue</seriesColors>
            <rangeGridlinesVisible>true</rangeGridlinesVisible>
        </chart>
        <chart type="LineChart">
            <orientation>Vertical</orientation>
            <categoryAxisLabel>Year</categoryAxisLabel>
            <seriesColors>red</seriesColors>
            <rangeGridlinesVisible>true</rangeGridlinesVisible>
        </chart>
    </configuration>

return
    jfreechart:stream-render("CombinedRangeChart", $config, doc("combinedrangedata.xml"))
