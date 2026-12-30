xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The measurements of the chips on a silicon wafer, as colors.
 : X and Y are the column and the row of a chip on a wafer, the color depends on Z.
 : Each color is used for one value, or for a range when there are more values than colors.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>WaferMapChart</title>
        <legend>true</legend>
        <outlineVisible>false</outlineVisible>
        <seriesColors>red,orange,gold,yellowgreen,green</seriesColors>
    </configuration>

return
    jfreechart:stream-render("WaferMapChart", $config, doc("waferdata.xml"))
