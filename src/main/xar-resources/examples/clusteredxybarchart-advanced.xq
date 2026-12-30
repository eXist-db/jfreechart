xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Arriving and departing flights for each day, as bars.
 : The bars of the series are drawn next to each other.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>ClusteredXYBarChart</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>Day</domainAxisLabel>
        <rangeAxisLabel>Flights</rangeAxisLabel>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>orange,blue</seriesColors>
    </configuration>

return
    jfreechart:stream-render("ClusteredXYBarChart", $config, doc("clusteredxydata.xml"))
