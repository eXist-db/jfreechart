xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Box plots of the response times for each day.
 : Box plots on a time axis.
 : Each item has an xs:dateTime or xs:date in X, and a list of values.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "XYBoxAndWhiskerChart",
        "timeAxisLabel": "Date",
        "valueAxisLabel": "Milliseconds",
        "dateFormat": "d-M",
        "rangeAutoRangeIncludesZero": false(),
        "seriesColors": "orange",
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("XYBoxAndWhiskerChart", $config, doc("boxandwhiskerxydata.xml"))
