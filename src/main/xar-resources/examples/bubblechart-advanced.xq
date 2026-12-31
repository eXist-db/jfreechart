xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2014 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two series of bubbles: Z is the size of the bubble at position X and Y.
 : The foregroundAlpha makes them transparent, and the margins keep them inside the chart.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "orientation": "Vertical",
        "height": 500,
        "width": 700,
        "title": "BubbleChart",
        (: "rangeLowerBound": 0, :)
        (: "rangeUpperBound": 10, :)
        (: "domainLowerBound": 0, :)
        (: "domainUpperBound": 10, :)
        "rangeAxisLabel": "Y",
        "domainAxisLabel": "X",
        "legend": true(),
        "foregroundAlpha": 0.65,
        "rangeLowerMargin": 0.55,
        "rangeUpperMargin": 0.55,
        "domainLowerMargin": 0.3,
        "domainUpperMargin": 0.3,
        "rangeIntegerTickUnits": false(),
        "domainIntegerTickUnits": true(),
        "domainGridlinesVisible": false(),
        "rangeGridlinesVisible": true(),
        "domainZeroBaselineVisible": true(),
        "rangeZeroBaselineVisible": true(),
        "domainAutoRangeIncludesZero": false(),
        "rangeAutoRangeIncludesZero": false()
    }

return
    jfreechart:stream-render( "BubbleChart", $config, doc("xyzdata.xml"))
