xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The lowest and highest temperature of each month, as floating bars.
 : The bars run from the Low to the High value.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "IntervalBarChart",
        "orientation": "Vertical",
        "categoryAxisLabel": "Month",
        "valueAxisLabel": "Temperature",
        "rangeGridlinesVisible": true(),
        "seriesColors": "orange"
    }

return
    jfreechart:stream-render("IntervalBarChart", $config, doc("intervaldata.xml"))
