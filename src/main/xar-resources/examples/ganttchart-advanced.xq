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
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>GanttChart</title>
        <categoryAxisLabel>Task</categoryAxisLabel>
        <timeAxisLabel>Date</timeAxisLabel>
        <dateFormat>d-MMM</dateFormat>
        <legend>true</legend>
        <seriesColors>gray,blue</seriesColors>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
    </configuration>

return
    jfreechart:stream-render("GanttChart", $config, doc("taskdata.xml"))
