xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The temperatures of a CPU and a GPU during a day.
 : The X values are of type xs:dateTime or xs:date.
 : The timeZone (default: UTC) is used for the dates on the axis, and for X values without a time zone.
 : The dateFormat is a pattern of java.text.SimpleDateFormat.
 : By default it depends on the range of the axis.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "TimeSeriesChart",
        "timeAxisLabel": "Time in Amsterdam",
        "timeAxisColor": "blue",
        "timeZone": "Europe/Amsterdam",
        "dateFormat": "d-M HH:mm",
        "valueAxisLabel": "Temperature",
        "valueAxisColor": "blue",
        "legend": true(),
        "lineWidth": 2,
        "seriesColors": ("red", "blue"),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true(),
        "rangeAutoRangeIncludesZero": false()
    }

return
    jfreechart:stream-render("TimeSeriesChart", $config, doc("timeseriesdata.xml"))
