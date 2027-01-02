xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The prices of a share for each day, as lines from the lowest to the highest price.
 : The data is an OHLCDataset, the same as for the CandlestickChart.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "HighLowChart",
        "timeAxisLabel": "Date",
        "valueAxisLabel": "Price",
        "dateFormat": "d-M",
        "rangeAutoRangeIncludesZero": false(),
        "lineWidth": 2,
        "seriesColors": "blue",
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("HighLowChart", $config, doc("ohlcdata.xml"))
