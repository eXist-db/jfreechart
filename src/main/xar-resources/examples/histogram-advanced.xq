xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : How often each response time occurs, for two servers.
 : The values are counted in a number of bins (histogramBins, default 10).
 : The bins are the same for all series.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "Histogram",
        "domainAxisLabel": "Milliseconds",
        "rangeAxisLabel": "Requests",
        "orientation": "Vertical",
        "legend": true(),
        "domainAutoRangeIncludesZero": false(),
        "histogramBins": 20,
        "foregroundAlpha": 0.6,
        "seriesColors": ("blue", "red"),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("Histogram", $config, doc("histogramdata.xml"))
