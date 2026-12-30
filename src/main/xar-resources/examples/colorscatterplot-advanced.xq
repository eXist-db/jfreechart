xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Temperatures on a map, as colored points.
 : Each point has the color of its Z value.
 : The seriesColors fade from the lowest to the highest value.
 : The valueAxisLabel is the label of the legend.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>ColorScatterPlot</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>Longitude</domainAxisLabel>
        <rangeAxisLabel>Latitude</rangeAxisLabel>
        <valueAxisLabel>Temperature</valueAxisLabel>
        <legend>true</legend>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
        <seriesColors>blue,gold,red</seriesColors>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
    </configuration>

return
    jfreechart:stream-render("ColorScatterPlot", $config, doc("colorscatterdata.xml"))
