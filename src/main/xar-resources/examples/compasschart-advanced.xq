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
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "CompassChart",
        "seriesColors": "red",
        "outlineVisible": false()
    }

return
    jfreechart:stream-render("CompassChart", $config, doc("valuedata.xml"))
