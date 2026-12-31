xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A line chart with extra information.
 : A target, a marked area, a style for each line and values with a format.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "orientation": "Vertical",
        "height": 500,
        "width": 700,
        "title": "LineChart",
        "subtitle": "With markers, line styles and labels",
        "categoryAxisLabel": "Quarter",
        "valueAxisLabel": "Sales",
        "legend": true(),
        "legendPosition": "right",
        "seriesColors": ("orange", "blue", "green"),
        "lineWidth": 2,
        "lineStyles": ("solid", "dashed", "dotted"),
        "shapesVisible": true(),
        "itemLabelsVisible": true(),
        "rangeGridlinesVisible": true(),
        "rangeNumberFormat": "€ 0",
        "rangeTickUnit": 10,
        "rangeMarkers": (
            map { "value": 70, "label": "Target", "color": "red" },
            map { "from": 20, "to": 30, "label": "Low", "color": "gold" }
        )
    }

return
    jfreechart:stream-render("LineChart", $config, doc("salesdata.xml"))
