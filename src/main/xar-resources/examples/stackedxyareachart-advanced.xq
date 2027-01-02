xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The total power of three sources during the day, as stacked areas.
 : The Y values with the same X are stacked.
 : An X value can be used once in each of the series.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "StackedXYAreaChart",
        "domainAxisLabel": "Hour",
        "rangeAxisLabel": "Power",
        "orientation": "Vertical",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": ("orange", "blue", "gray")
    }

return
    jfreechart:stream-render("StackedXYAreaChart", $config, doc("stackedxydata.xml"))
