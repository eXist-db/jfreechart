xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : All scores of two groups in each season, as points.
 : Uses the same data as the BoxAndWhiskerChart, but shows each of the values.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "CategoryScatterPlot",
        "orientation": "Vertical",
        "categoryAxisLabel": "Season",
        "valueAxisLabel": "Score",
        "legend": true(),
        "rangeGridlinesVisible": true(),
        "rangeAutoRangeIncludesZero": false(),
        "seriesColors": ("orange", "green")
    }

return
    jfreechart:stream-render("CategoryScatterPlot", $config, doc("boxandwhiskerdata.xml"))
