xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The load of a system during two and a half days.
 : The same as the XYLineChart, but faster for large amounts of data: values that cannot be seen are skipped.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "SamplingXYLineChart",
        "orientation": "Vertical",
        "domainAxisLabel": "Hour",
        "rangeAxisLabel": "Load",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": "blue"
    }

return
    jfreechart:stream-render("SamplingXYLineChart", $config, doc("cyclicdata.xml"))
