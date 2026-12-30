xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two temperature forecasts with their uncertainty.
 : The data is a YIntervalDataset: the area between YLow and YHigh is shown around the line of the Y values.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>DeviationChart</title>
        <domainAxisLabel>Day</domainAxisLabel>
        <rangeAxisLabel>Temperature</rangeAxisLabel>
        <orientation>Vertical</orientation>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
        <seriesColors>red,blue</seriesColors>
        <lineWidth>2</lineWidth>
    </configuration>

return
    jfreechart:stream-render("DeviationChart", $config, doc("deviationdata.xml"))
