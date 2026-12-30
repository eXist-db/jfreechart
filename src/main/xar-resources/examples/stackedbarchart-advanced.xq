xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The total sales of all regions, as stacked bars.
 : The values of the series are added up for each of the keys.
 : The labels of the axes are the domainAxisLabel and rangeAxisLabel.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>StackedBarChart</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>Quarter</domainAxisLabel>
        <rangeAxisLabel>Sales</rangeAxisLabel>
        <legend>true</legend>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>orange,blue,green</seriesColors>
    </configuration>

return
    jfreechart:stream-render("StackedBarChart", $config, doc("salesdata.xml"))
