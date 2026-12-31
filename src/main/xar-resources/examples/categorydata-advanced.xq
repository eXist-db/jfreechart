xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2010 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A bar chart with horizontal bars, a fixed range, own colors, and the value next to each bar.
 : The categoryItemLabelGeneratorParameter is the pattern of the labels: {2} is the value.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "orientation": "Horizontal",
        "height": 500,
        "width": 700,
        "title": "BarChart",
        "rangeLowerBound": 0.0,
        "rangeUpperBound": 100.0,
        "categoryItemLabelGeneratorClass": "org.jfree.chart.labels.StandardCategoryItemLabelGenerator",
        "categoryItemLabelGeneratorParameter": "- {2}",
        "seriesColors": ("orange", "blue")
    }

return
    jfreechart:stream-render("BarChart", $config, doc("categorydata-advanced.xml"))
