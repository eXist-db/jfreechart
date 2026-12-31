xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The prices of a share above the traded volume.
 : Charts above each other, with the same domain axis.
 : There is a chart for each dataset of the CombinedDataset, in the same order, with its own configuration.
 : The weight is the size compared to the other charts.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "CombinedDomainChart",
        "legend": false(),
        "charts": (
            map {
                "type": "CandlestickChart",
                "weight": 3,
                "timeAxisLabel": "Date",
                "valueAxisLabel": "Price",
                "dateFormat": "d-M",
                "rangeAutoRangeIncludesZero": false(),
                "domainGridlinesVisible": true(),
                "rangeGridlinesVisible": true()
            },
            map {
                "type": "TimeSeriesBarChart",
                "valueAxisLabel": "Volume",
                "seriesColors": "gray",
                "domainGridlinesVisible": true(),
                "rangeGridlinesVisible": true()
            }
        )
    }

return
    jfreechart:stream-render("CombinedDomainChart", $config, doc("pricevolumedata.xml"))
