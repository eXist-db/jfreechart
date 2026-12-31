xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : How the profit follows from the sales and the costs.
 : Each value is added to the previous ones, the last one must be the total.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "WaterfallChart",
        "orientation": "Vertical",
        "categoryAxisLabel": "Result",
        "valueAxisLabel": "Amount",
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("WaterfallChart", $config, doc("waterfalldata.xml"))
