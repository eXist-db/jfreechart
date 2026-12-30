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
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>TimeSeriesBarChart</title>
        <timeAxisLabel>Date</timeAxisLabel>
        <valueAxisLabel>Orders</valueAxisLabel>
        <dateFormat>d-M</dateFormat>
        <legend>true</legend>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <seriesColors>blue</seriesColors>
    </configuration>

return
    jfreechart:stream-render("TimeSeriesBarChart", $config, doc("dailydata.xml"))
