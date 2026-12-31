xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2014 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two series of points, that are not connected by lines.
 : The dotWidth and dotHeight set the size of the points, the margins add space around them.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "orientation": "Vertical",
        "height": 500,
        "width": 700,
        "title": "ScatterPlot",
        (: "rangeLowerBound": 0, :)
        (: "rangeUpperBound": 3, :)
        (: "domainLowerBound": 0, :)
        (: "domainUpperBound": 4, :)
        "rangeAxisLabel": "Y",
        "domainAxisLabel": "X",
        "legend": true(),
        "foregroundAlpha": 0.50,
        "rangeLowerMargin": 0.55,
        "rangeUpperMargin": 0.55,
        "domainLowerMargin": 0.3,
        "domainUpperMargin": 0.3,
        "rangeIntegerTickUnits": true(),
        "domainIntegerTickUnits": true(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "domainZeroBaselineVisible": true(),
        "rangeZeroBaselineVisible": true(),
        "domainAutoRangeIncludesZero": false(),
        "rangeAutoRangeIncludesZero": false(),
        "dotHeight": 25,
        "dotWidth": 20
    }

return
    jfreechart:stream-render( "ScatterPlot", $config, doc("xydata.xml"))
