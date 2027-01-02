xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The number of visitors for each hour, as bars.
 : A bar chart with numbers instead of keys.
 : The bars have a width of 1.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "XYBarChart",
        "orientation": "Vertical",
        "domainAxisLabel": "Hour",
        "rangeAxisLabel": "Visitors",
        "rangeGridlinesVisible": true(),
        "domainAutoRangeIncludesZero": false(),
        "domainIntegerTickUnits": true(),
        "seriesColors": "blue"
    }

return
    jfreechart:stream-render("XYBarChart", $config, doc("xybardata.xml"))
