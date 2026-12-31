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
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "ThermometerChart",
        "rangeLowerBound": -20,
        "rangeUpperBound": 100,
        "valueAxisLabel": "Degrees",
        "outlineVisible": false()
    }

return
    jfreechart:stream-render("ThermometerChart", $config, doc("valuedata.xml"))
