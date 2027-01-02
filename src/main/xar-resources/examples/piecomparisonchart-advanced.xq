xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A pie chart that shows what changed since the previous values.
 : The CombinedDataset has two PieDatasets: the current values and the previous values.
 : The color shows the difference, green is an increase and red is a decrease.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "PieComparisonChart",
        "legend": false(),
        "outlineVisible": false()
    }

return
    jfreechart:stream-render("PieComparisonChart", $config, doc("piecomparisondata.xml"))
