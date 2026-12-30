xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The difference between income and costs for each month.
 : Needs one or two series.
 : The area between them is green where the first one is higher, and red where it is lower.
 : With one series, the difference with zero is shown.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>XYDifferenceChart</title>
        <domainAxisLabel>Month</domainAxisLabel>
        <rangeAxisLabel>Amount</rangeAxisLabel>
        <orientation>Vertical</orientation>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
        <seriesColors>green,red</seriesColors>
        <lineWidth>2</lineWidth>
    </configuration>

return
    jfreechart:stream-render("XYDifferenceChart", $config, doc("differencedata.xml"))
