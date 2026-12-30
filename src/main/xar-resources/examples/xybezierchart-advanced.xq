xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two series with smooth lines (Bezier curves).
 : A line chart with curved lines, that are different from the lines of the XYSplineChart.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>XYBezierChart</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>X</domainAxisLabel>
        <rangeAxisLabel>Y</rangeAxisLabel>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>red,blue</seriesColors>
        <lineWidth>2</lineWidth>
    </configuration>

return
    jfreechart:stream-render("XYBezierChart", $config, doc("splinedata.xml"))
