xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The sales for each quarter next to the average for each year.
 : Charts next to each other, with the same range axis.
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
        "title": "CombinedRangeChart",
        "legend": true(),
        "charts": (
            map {
                "type": "BarChart",
                "weight": 2,
                "orientation": "Vertical",
                "categoryAxisLabel": "Quarter",
                "valueAxisLabel": "Sales",
                "seriesColors": ("orange", "blue"),
                "rangeGridlinesVisible": true()
            },
            map {
                "type": "LineChart",
                "orientation": "Vertical",
                "categoryAxisLabel": "Year",
                "seriesColors": "red",
                "rangeGridlinesVisible": true()
            }
        )
    }

return
    jfreechart:stream-render("CombinedRangeChart", $config, doc("combinedrangedata.xml"))
