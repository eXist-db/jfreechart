xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two temperature forecasts with their uncertainty, as steps.
 : The same as the DeviationChart, but with steps.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "DeviationStepChart",
        "orientation": "Vertical",
        "domainAxisLabel": "Day",
        "rangeAxisLabel": "Temperature",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "rangeAutoRangeIncludesZero": false(),
        "seriesColors": ("red", "blue"),
        "lineWidth": 2
    }

return
    jfreechart:stream-render("DeviationStepChart", $config, doc("deviationdata.xml"))
