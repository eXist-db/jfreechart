xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two series with smooth lines (splines).
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "XYSplineChart",
        "domainAxisLabel": "X",
        "rangeAxisLabel": "Y",
        "orientation": "Vertical",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": ("red", "blue"),
        "lineWidth": 2
    }

return
    jfreechart:stream-render("XYSplineChart", $config, doc("splinedata.xml"))
