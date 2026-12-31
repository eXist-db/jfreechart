xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The sales of each region, as a line with steps instead of slopes.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "CategoryStepChart",
        "orientation": "Vertical",
        "categoryAxisLabel": "Quarter",
        "valueAxisLabel": "Sales",
        "legend": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": ("orange", "blue", "green"),
        "rangeAutoRangeIncludesZero": false()
    }

return
    jfreechart:stream-render("CategoryStepChart", $config, doc("salesdata.xml"))
