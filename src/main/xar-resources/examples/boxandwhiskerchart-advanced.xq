xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Box plots of the scores of two groups in each season.
 : Each item has a list of values.
 : The median, mean, quartiles and outliers are calculated.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "BoxAndWhiskerChart",
        "categoryAxisLabel": "Season",
        "valueAxisLabel": "Score",
        "orientation": "Vertical",
        "legend": true(),
        "rangeAutoRangeIncludesZero": false(),
        "seriesColors": ("orange", "green"),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("BoxAndWhiskerChart", $config, doc("boxandwhiskerdata.xml"))
