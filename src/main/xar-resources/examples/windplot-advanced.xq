xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The direction and force of the wind for each day, as arrows.
 : The Direction is an hour of the clock: 12 is north, 3 is east.
 : The Force is a number up to 12.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "WindPlot",
        "timeAxisLabel": "Date",
        "valueAxisLabel": "Force",
        "dateFormat": "d-M",
        "seriesColors": "blue",
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("WindPlot", $config, doc("winddata.xml"))
