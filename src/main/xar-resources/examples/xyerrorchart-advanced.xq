xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The measurements of a sensor, with a margin for each value.
 : The data is a YIntervalDataset: the margin runs from YLow to YHigh, and does not have to be the same on both
 : sides of Y.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "XYErrorChart",
        "orientation": "Vertical",
        "domainAxisLabel": "Day",
        "rangeAxisLabel": "Measurement",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "seriesColors": "blue",
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("XYErrorChart", $config, doc("yintervaldata.xml"))
