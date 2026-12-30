xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The lowest and highest temperature of each month, as floating bars.
 : The bars run from the Low to the High value.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>IntervalBarChart</title>
        <orientation>Vertical</orientation>
        <categoryAxisLabel>Month</categoryAxisLabel>
        <valueAxisLabel>Temperature</valueAxisLabel>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>orange</seriesColors>
    </configuration>

return
    jfreechart:stream-render("IntervalBarChart", $config, doc("intervaldata.xml"))
