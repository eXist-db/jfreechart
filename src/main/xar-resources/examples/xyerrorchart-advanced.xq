xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The measurements of a sensor, with a margin for each value.
 : The data is a YIntervalDataset: the margin runs from YLow to YHigh, and does not have to be the same on both
 : sides of Y.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>XYErrorChart</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>Day</domainAxisLabel>
        <rangeAxisLabel>Measurement</rangeAxisLabel>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <seriesColors>blue</seriesColors>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
    </configuration>

return
    jfreechart:stream-render("XYErrorChart", $config, doc("yintervaldata.xml"))
