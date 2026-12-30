xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A percentage on a meter with a needle.
 : Shows one value between the rangeLowerBound (default 0) and the rangeUpperBound (default 100).
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>MeterChart</title>
        <valueAxisLabel>%</valueAxisLabel>
        <seriesColors>blue</seriesColors>
    </configuration>

return
    jfreechart:stream-render("MeterChart", $config, doc("valuedata.xml"))
