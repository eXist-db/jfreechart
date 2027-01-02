xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The total sales of all regions, as stacked bars.
 : The values of the series are added up for each of the keys.
 : The labels of the axes are the domainAxisLabel and rangeAxisLabel.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "StackedBarChart",
        "orientation": "Vertical",
        "domainAxisLabel": "Quarter",
        "rangeAxisLabel": "Sales",
        "legend": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": ("orange", "blue", "green")
    }

return
    jfreechart:stream-render("StackedBarChart", $config, doc("salesdata.xml"))
