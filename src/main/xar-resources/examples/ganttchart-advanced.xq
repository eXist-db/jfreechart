xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The planned and actual periods of the tasks in a project.
 : Tasks with a Start and an End, of type xs:dateTime or xs:date.
 : The PercentComplete is optional.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    map {
        "imageType": request:get-parameter("imageType", "svgz"),
        "height": 500,
        "width": 700,
        "title": "GanttChart",
        "categoryAxisLabel": "Task",
        "timeAxisLabel": "Date",
        "dateFormat": "d-MMM",
        "legend": true(),
        "seriesColors": ("gray", "blue"),
        "domainGridlinesVisible": true(),
        "rangeGridlinesVisible": true()
    }

return
    jfreechart:stream-render("GanttChart", $config, doc("taskdata.xml"))
