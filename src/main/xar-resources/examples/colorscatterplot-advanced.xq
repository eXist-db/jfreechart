xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Temperatures on a map, as colored points.
 : Each point has the color of its Z value.
 : The seriesColors fade from the lowest to the highest value.
 : The valueAxisLabel is the label of the legend.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "ColorScatterPlot",
        "orientation": "Vertical",
        "domainAxisLabel": "Longitude",
        "rangeAxisLabel": "Latitude",
        "valueAxisLabel": "Temperature",
        "legend": true(),
        "rangeAutoRangeIncludesZero": false(),
        "seriesColors": ("blue", "gold", "red"),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("ColorScatterPlot", $config, doc("colorscatterdata.xml"))
