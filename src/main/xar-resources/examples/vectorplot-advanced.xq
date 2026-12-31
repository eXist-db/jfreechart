xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The direction and strength of a current, as arrows.
 : An arrow for each item, from X and Y to X + DeltaX and Y + DeltaY.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "VectorPlot",
        "orientation": "Vertical",
        "domainAxisLabel": "X",
        "rangeAxisLabel": "Y",
        "seriesColors": "blue",
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("VectorPlot", $config, doc("vectordata.xml"))
