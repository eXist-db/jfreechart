xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2009 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A bar chart with only a few options.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "orientation": "Horizontal",
        "height": 500,
        "width": 500,
        "title": "BarChart"
    }

return
    jfreechart:stream-render("BarChart", $config, doc("categorydata.xml"))
