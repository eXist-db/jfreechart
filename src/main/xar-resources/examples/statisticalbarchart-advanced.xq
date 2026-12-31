xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The average growth for each week, as bars with a margin.
 : Each Value has a Deviation, that is shown as a margin on both sides of the value.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "StatisticalBarChart",
        "orientation": "Vertical",
        "categoryAxisLabel": "Period",
        "valueAxisLabel": "Growth",
        "legend": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": ("orange", "lightblue")
    }

return
    jfreechart:stream-render("StatisticalBarChart", $config, doc("statisticaldata.xml"))
