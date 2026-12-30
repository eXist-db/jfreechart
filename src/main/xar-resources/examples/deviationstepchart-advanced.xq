xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two temperature forecasts with their uncertainty, as steps.
 : The same as the DeviationChart, but with steps.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>DeviationStepChart</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>Day</domainAxisLabel>
        <rangeAxisLabel>Temperature</rangeAxisLabel>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
        <seriesColors>red,blue</seriesColors>
        <lineWidth>2</lineWidth>
    </configuration>

return
    jfreechart:stream-render("DeviationStepChart", $config, doc("deviationdata.xml"))
