xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The difference between income and costs for each month.
 : Needs one or two series.
 : The area between them is green where the first one is higher, and red where it is lower.
 : With one series, the difference with zero is shown.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "XYDifferenceChart",
        "domainAxisLabel": "Month",
        "rangeAxisLabel": "Amount",
        "orientation": "Vertical",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "rangeAutoRangeIncludesZero": false(),
        "seriesColors": ("green", "red"),
        "lineWidth": 2
    }

return
    jfreechart:stream-render("XYDifferenceChart", $config, doc("differencedata.xml"))
