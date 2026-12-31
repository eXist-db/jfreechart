xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The share of each region in the sales, with a pie for each quarter.
 : A pie for each of the keys.
 : Use tableOrder "row" for a pie for each of the series.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "MultiplePieChart",
        "legend": true(),
        "tableOrder": "column",
        "sectionColors": ("orange", "blue", "green"),
        "outlineVisible": false()
    }

return
    jfreechart:stream-render("MultiplePieChart", $config, doc("salesdata.xml"))
