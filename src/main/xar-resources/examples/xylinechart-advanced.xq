xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The height of two trees over the years.
 : A line chart for X values that are numbers, with the right distance between them.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "XYLineChart",
        "orientation": "Vertical",
        "domainAxisLabel": "Year",
        "rangeAxisLabel": "Height",
        "legend": true(),
        "lineWidth": 2,
        "seriesColors": ("red", "blue"),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("XYLineChart", $config, doc("xylinedata.xml"))
