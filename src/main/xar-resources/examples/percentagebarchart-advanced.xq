xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The share of each region in the sales, as stacked bars.
 : The bars show percentages, with colors for a dark background.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "orientation": "Vertical",
        "height": 500,
        "width": 700,
        "title": "StackedBarChart",
        "categoryAxisLabel": "Quarter",
        "legend": true(),
        "stackedAsPercentages": true(),
        "seriesColors": ("orange", "dodgerblue", "limegreen"),
        "categoryMargin": 0.4,
        "chartBackgroundColor": "222831",
        "plotBackgroundColor": "222831",
        "textColor": "white",
        "gridlineColor": "gray",
        "rangeGridlinesVisible": true(),
        "fontFamily": "SansSerif",
        "titleFontSize": 22,
        "tickLabelFontSize": 13
    }

return
    jfreechart:stream-render("StackedBarChart", $config, doc("salesdata.xml"))
