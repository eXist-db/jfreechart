xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The ratings of two models, as shapes in a web.
 : Each key has an axis.
 : The axes start at zero, and end at the rangeUpperBound.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "SpiderWebChart",
        "chartBackgroundColor": "white",
        "legend": true(),
        "seriesColors": ("red", "blue"),
        "rangeUpperBound": 10,
        "outlineVisible": false()
    }

return
    jfreechart:stream-render("SpiderWebChart", $config, doc("spiderwebdata.xml"))
