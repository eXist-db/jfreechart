xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The differences between the sales of the regions.
 : A line between the lowest and the highest value of the series.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "MinMaxChart",
        "orientation": "Vertical",
        "categoryAxisLabel": "Quarter",
        "valueAxisLabel": "Sales",
        "legend": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": ("orange", "blue", "green"),
        "rangeAutoRangeIncludesZero": false()
    }

return
    jfreechart:stream-render("MinMaxChart", $config, doc("salesdata.xml"))
