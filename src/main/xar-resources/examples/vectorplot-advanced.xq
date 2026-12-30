xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The direction and strength of a current, as arrows.
 : An arrow for each item, from X and Y to X + DeltaX and Y + DeltaY.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>VectorPlot</title>
        <orientation>Vertical</orientation>
        <domainAxisLabel>X</domainAxisLabel>
        <rangeAxisLabel>Y</rangeAxisLabel>
        <seriesColors>blue</seriesColors>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
    </configuration>

return
    jfreechart:stream-render("VectorPlot", $config, doc("vectordata.xml"))
