xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The positions of 400 particles.
 : A dot for each of the values, for large amounts of data.
 : All series have the same color.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "FastScatterPlot",
        "domainAxisLabel": "X",
        "rangeAxisLabel": "Y",
        "seriesColors": "blue",
        "domainAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("FastScatterPlot", $config, doc("scatterdata.xml"))
