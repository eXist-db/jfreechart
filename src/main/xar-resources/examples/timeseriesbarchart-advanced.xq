xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The number of orders for each day.
 : Bars on a time axis: the X values are of type xs:dateTime or xs:date.
 : The bars of the series are drawn in front of each other.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "TimeSeriesBarChart",
        "timeAxisLabel": "Date",
        "valueAxisLabel": "Orders",
        "dateFormat": "d-M",
        "legend": true(),
        "rangeGridlinesVisible": true(),
        "seriesColors": "blue"
    }

return
    jfreechart:stream-render("TimeSeriesBarChart", $config, doc("dailydata.xml"))
