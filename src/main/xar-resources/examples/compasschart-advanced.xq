xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A compass that points to one value.
 : The value is a direction in degrees, clockwise from north.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>CompassChart</title>
        <seriesColors>red</seriesColors>
        <outlineVisible>false</outlineVisible>
    </configuration>

return
    jfreechart:stream-render("CompassChart", $config, doc("valuedata.xml"))
