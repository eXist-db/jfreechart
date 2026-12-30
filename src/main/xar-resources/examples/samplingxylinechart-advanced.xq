xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The load of a system during two and a half days.
 : The same as the XYLineChart, but faster for large amounts of data: values that cannot be seen are skipped.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>SamplingXYLineChart</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>Hour</domainAxisLabel>
        <rangeAxisLabel>Load</rangeAxisLabel>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>blue</seriesColors>
    </configuration>

return
    jfreechart:stream-render("SamplingXYLineChart", $config, doc("cyclicdata.xml"))
