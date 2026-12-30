xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The height of two trees over the years.
 : A line chart for X values that are numbers, with the right distance between them.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>XYLineChart</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>Year</domainAxisLabel>
        <rangeAxisLabel>Height</rangeAxisLabel>
        <legend>true</legend>
        <lineWidth>2</lineWidth>
        <seriesColors>red,blue</seriesColors>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
    </configuration>

return
    jfreechart:stream-render("XYLineChart", $config, doc("xylinedata.xml"))
