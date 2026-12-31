xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2014 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two series of numbers, as areas.
 : Shows the options for the range, the ticks and the grid lines of both axes.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "orientation": "Vertical",
        "height": 500,
        "width": 700,
        "title": "XYAreaChart",
        (: "rangeLowerBound": 0, :)
        (: "rangeUpperBound": 10, :)
        (: "domainLowerBound": 0, :)
        (: "domainUpperBound": 10, :)
        "rangeAxisLabel": "Y",
        "domainAxisLabel": "X",
        "legend": true(),
        "rangeIntegerTickUnits": true(),
        "domainIntegerTickUnits": true(),
        "domainGridlinesVisible": false(),
        "rangeGridlinesVisible": true(),
        "domainZeroBaselineVisible": false(),
        "rangeZeroBaselineVisible": true(),
        "domainAutoRangeIncludesZero": false(),
        "rangeAutoRangeIncludesZero": true()
    }

return
    jfreechart:stream-render( "XYAreaChart", $config, doc("xydata-xyareachart.xml"))
