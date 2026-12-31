xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2014 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A pie chart with a hole in the middle.
 : The shadow, the background and the outlines are turned off.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "orientation": "Vertical",
        "height": 500,
        "width": 700,
        "title": "RingChart",
        "pieShadowColor": "null",
        "plotBackgroundColor": "null",
        "outlineVisible": false(),
        "pieSectionOutlinesVisible": false(),
        "foregroundAlpha": 0.9,
        "legend": false()
    }

return
    jfreechart:stream-render( "RingChart", $config, doc("piedata-ringchart.xml"))
