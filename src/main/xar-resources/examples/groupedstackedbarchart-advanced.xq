xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The sales of books and music, with a stacked bar for each year.
 : Each Series has a group attribute.
 : Only the values of series of the same group are stacked.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>GroupedStackedBarChart</title>
        <orientation>Vertical</orientation>
        <categoryAxisLabel>Quarter</categoryAxisLabel>
        <valueAxisLabel>Sales</valueAxisLabel>
        <legend>true</legend>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>orange,blue,gold,lightblue</seriesColors>
    </configuration>

return
    jfreechart:stream-render("GroupedStackedBarChart", $config, doc("groupeddata.xml"))
