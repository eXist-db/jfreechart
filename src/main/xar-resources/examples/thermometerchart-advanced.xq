xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A temperature on a thermometer.
 : Shows one value between the rangeLowerBound (default 0) and the rangeUpperBound (default 100).
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>ThermometerChart</title>
        <rangeLowerBound>-20</rangeLowerBound>
        <rangeUpperBound>100</rangeUpperBound>
        <valueAxisLabel>Degrees</valueAxisLabel>
        <outlineVisible>false</outlineVisible>
    </configuration>

return
    jfreechart:stream-render("ThermometerChart", $config, doc("valuedata.xml"))
