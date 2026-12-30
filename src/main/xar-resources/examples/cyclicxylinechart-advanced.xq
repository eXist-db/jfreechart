xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The load of a system, on an axis that repeats every day.
 : The domain axis shows one period (domainCyclePeriod), the last values overwrite the first ones.
 : Here the axis shows the last 24 hours, the data ends at the vertical line.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>CyclicXYLineChart</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>Hour</domainAxisLabel>
        <rangeAxisLabel>Load</rangeAxisLabel>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <domainCyclePeriod>24</domainCyclePeriod>
        <seriesColors>blue</seriesColors>
    </configuration>

return
    jfreechart:stream-render("CyclicXYLineChart", $config, doc("cyclicdata.xml"))
