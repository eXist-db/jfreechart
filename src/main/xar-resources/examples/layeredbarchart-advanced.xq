xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The sales of each region, as bars in front of each other.
 : The bars of the series are drawn in front of each other, each one is narrower than the previous one.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "LayeredBarChart",
        "orientation": "Vertical",
        "categoryAxisLabel": "Quarter",
        "valueAxisLabel": "Sales",
        "legend": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": ("orange", "blue", "green")
    }

return
    jfreechart:stream-render("LayeredBarChart", $config, doc("salesdata.xml"))
