xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The number of visitors for each hour of the week, as colored blocks.
 : Each block has the color of its Z value.
 : The seriesColors fade from the lowest to the highest value.
 : The valueAxisLabel is the label of the legend.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "HeatMapChart",
        "orientation": "Vertical",
        "domainAxisLabel": "Hour",
        "rangeAxisLabel": "Day",
        "valueAxisLabel": "Visitors",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "rangeAutoRangeIncludesZero": false(),
        "domainIntegerTickUnits": true(),
        "rangeIntegerTickUnits": true(),
        "seriesColors": ("white", "orange", "red")
    }

return
    jfreechart:stream-render("HeatMapChart", $config, doc("heatmapdata.xml"))
