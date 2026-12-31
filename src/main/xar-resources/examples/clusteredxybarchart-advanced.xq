xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Arriving and departing flights for each day, as bars.
 : The bars of the series are drawn next to each other.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "ClusteredXYBarChart",
        "orientation": "Vertical",
        "domainAxisLabel": "Day",
        "rangeAxisLabel": "Flights",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": ("orange", "blue")
    }

return
    jfreechart:stream-render("ClusteredXYBarChart", $config, doc("clusteredxydata.xml"))
