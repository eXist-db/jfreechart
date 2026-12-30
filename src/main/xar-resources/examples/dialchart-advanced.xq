xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A speed on a round dial with a needle.
 : Shows one value between the rangeLowerBound (default 0) and the rangeUpperBound (default 100).
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>DialChart</title>
        <valueAxisLabel>km/h</valueAxisLabel>
        <rangeUpperBound>120</rangeUpperBound>
    </configuration>

return
    jfreechart:stream-render("DialChart", $config, doc("valuedata.xml"))
