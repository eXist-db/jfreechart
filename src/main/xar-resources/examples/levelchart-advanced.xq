xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The sales of each region, as short horizontal lines.
 : A short line for each of the values.
 : In an OverlayChart it can show targets for the bars of a BarChart.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "LevelChart",
        "orientation": "Vertical",
        "categoryAxisLabel": "Quarter",
        "valueAxisLabel": "Sales",
        "legend": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": ("orange", "blue", "green"),
        "rangeAutoRangeIncludesZero": false()
    }

return
    jfreechart:stream-render("LevelChart", $config, doc("salesdata.xml"))
