xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The prices of a share for each day, as candlesticks.
 : The data is an OHLCDataset, with the xs:dateTime or xs:date values in X.
 : The Volume is optional, it is shown as gray bars.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "CandlestickChart",
        "timeAxisLabel": "Date",
        "valueAxisLabel": "Price",
        "dateFormat": "d-M",
        "rangeAutoRangeIncludesZero": false(),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("CandlestickChart", $config, doc("ohlcdata.xml"))
