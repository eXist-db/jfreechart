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
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "WaferMapChart",
        "legend": true(),
        "outlineVisible": false(),
        "seriesColors": ("red", "orange", "gold", "yellowgreen", "green")
    }

return
    jfreechart:stream-render("WaferMapChart", $config, doc("waferdata.xml"))
