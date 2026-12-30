xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The number of open connections, as an area with steps.
 : Each Y value is kept until the next X value.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>XYStepAreaChart</title>
        <domainAxisLabel>Hour</domainAxisLabel>
        <rangeAxisLabel>Connections</rangeAxisLabel>
        <orientation>Vertical</orientation>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>blue</seriesColors>
        <foregroundAlpha>0.6</foregroundAlpha>
    </configuration>

return
    jfreechart:stream-render("XYStepAreaChart", $config, doc("stepdata.xml"))
