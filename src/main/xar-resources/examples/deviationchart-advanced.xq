xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two temperature forecasts with their uncertainty.
 : The data is a YIntervalDataset: the area between YLow and YHigh is shown around the line of the Y values.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "DeviationChart",
        "domainAxisLabel": "Day",
        "rangeAxisLabel": "Temperature",
        "orientation": "Vertical",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "rangeAutoRangeIncludesZero": false(),
        "seriesColors": ("red", "blue"),
        "lineWidth": 2
    }

return
    jfreechart:stream-render("DeviationChart", $config, doc("deviationdata.xml"))
