xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Box plots of the scores of two groups in each season.
 : Each item has a list of values.
 : The median, mean, quartiles and outliers are calculated.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>BoxAndWhiskerChart</title>
        <categoryAxisLabel>Season</categoryAxisLabel>
        <valueAxisLabel>Score</valueAxisLabel>
        <orientation>Vertical</orientation>
        <legend>true</legend>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
        <seriesColors>orange,green</seriesColors>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
    </configuration>

return
    jfreechart:stream-render("BoxAndWhiskerChart", $config, doc("boxandwhiskerdata.xml"))
