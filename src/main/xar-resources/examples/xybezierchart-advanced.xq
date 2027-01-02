xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two series with smooth lines (Bezier curves).
 : A line chart with curved lines, that are different from the lines of the XYSplineChart.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "XYBezierChart",
        "orientation": "Vertical",
        "domainAxisLabel": "X",
        "rangeAxisLabel": "Y",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": ("red", "blue"),
        "lineWidth": 2
    }

return
    jfreechart:stream-render("XYBezierChart", $config, doc("splinedata.xml"))
