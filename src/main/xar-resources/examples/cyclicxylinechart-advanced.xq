xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The load of a system, on an axis that repeats every day.
 : The domain axis shows one period (domainCyclePeriod), the last values overwrite the first ones.
 : Here the axis shows the last 24 hours, the data ends at the vertical line.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "CyclicXYLineChart",
        "orientation": "Vertical",
        "domainAxisLabel": "Hour",
        "rangeAxisLabel": "Load",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "domainCyclePeriod": 24,
        "seriesColors": "blue"
    }

return
    jfreechart:stream-render("CyclicXYLineChart", $config, doc("cyclicdata.xml"))
