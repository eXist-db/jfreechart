xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The rainfall as bars, with the temperature as a line on top.
 : Charts on top of each other.
 : Each one has its own range axis, unless it has "sharedRangeAxis": true().
 : There is a chart for each dataset of the CombinedDataset, in the same order, with its own configuration.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "OverlayChart",
        "legend": true(),
        "charts": (
            map {
                "type": "BarChart",
                "orientation": "Vertical",
                "categoryAxisLabel": "Month",
                "valueAxisLabel": "Rainfall",
                "seriesColors": "lightblue",
                "rangeGridlinesVisible": true()
            },
            map {
                "type": "LineChart",
                "orientation": "Vertical",
                "valueAxisLabel": "Temperature",
                "valueAxisColor": "red",
                "seriesColors": "red"
            }
        )
    }

return
    jfreechart:stream-render("OverlayChart", $config, doc("climatedata.xml"))
