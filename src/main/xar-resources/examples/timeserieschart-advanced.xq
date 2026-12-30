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
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>TimeSeriesChart</title>
        <timeAxisLabel>Time in Amsterdam</timeAxisLabel>
        <timeAxisColor>blue</timeAxisColor>
        <timeZone>Europe/Amsterdam</timeZone>
        <dateFormat>d-M HH:mm</dateFormat>
        <valueAxisLabel>Temperature</valueAxisLabel>
        <valueAxisColor>blue</valueAxisColor>
        <legend>true</legend>
        <lineWidth>2</lineWidth>
        <seriesColors>red,blue</seriesColors>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
    </configuration>

return
    jfreechart:stream-render("TimeSeriesChart", $config, doc("timeseriesdata.xml"))
