xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The ratings of two models, as shapes in a web.
 : Each key has an axis.
 : The axes start at zero, and end at the rangeUpperBound.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>SpiderWebChart</title>
        <chartBackgroundColor>white</chartBackgroundColor>
        <legend>true</legend>
        <seriesColors>red,blue</seriesColors>
        <rangeUpperBound>10</rangeUpperBound>
        <outlineVisible>false</outlineVisible>
    </configuration>

return
    jfreechart:stream-render("SpiderWebChart", $config, doc("spiderwebdata.xml"))
