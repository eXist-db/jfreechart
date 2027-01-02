xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The number of open connections, as an area with steps.
 : Each Y value is kept until the next X value.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "XYStepAreaChart",
        "domainAxisLabel": "Hour",
        "rangeAxisLabel": "Connections",
        "orientation": "Vertical",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": "blue",
        "foregroundAlpha": 0.6
    }

return
    jfreechart:stream-render("XYStepAreaChart", $config, doc("stepdata.xml"))
