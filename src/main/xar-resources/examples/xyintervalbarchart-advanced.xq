xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The lowest and highest measurement of a sensor for each day.
 : The data is a YIntervalDataset: the bars run from YLow to YHigh.
 : The width of the bars depends on the distance between the X values.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "XYIntervalBarChart",
        "orientation": "Vertical",
        "domainAxisLabel": "Day",
        "rangeAxisLabel": "Measurement",
        "domainAutoRangeIncludesZero": false(),
        "rangeGridlinesVisible": true(),
        "seriesColors": "blue"
    }

return
    jfreechart:stream-render("XYIntervalBarChart", $config, doc("yintervaldata.xml"))
