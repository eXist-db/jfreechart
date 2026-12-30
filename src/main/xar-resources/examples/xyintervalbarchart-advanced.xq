xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The lowest and highest measurement of a sensor for each day.
 : The data is a YIntervalDataset: the bars run from YLow to YHigh.
 : The width of the bars depends on the distance between the X values.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>XYIntervalBarChart</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>Day</domainAxisLabel>
        <rangeAxisLabel>Measurement</rangeAxisLabel>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>blue</seriesColors>
    </configuration>

return
    jfreechart:stream-render("XYIntervalBarChart", $config, doc("yintervaldata.xml"))
