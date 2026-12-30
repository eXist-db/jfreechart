xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The direction and force of the wind for each day, as arrows.
 : The Direction is an hour of the clock: 12 is north, 3 is east.
 : The Force is a number up to 12.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>WindPlot</title>
        <timeAxisLabel>Date</timeAxisLabel>
        <valueAxisLabel>Force</valueAxisLabel>
        <dateFormat>d-M</dateFormat>
        <seriesColors>blue</seriesColors>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
    </configuration>

return
    jfreechart:stream-render("WindPlot", $config, doc("winddata.xml"))
