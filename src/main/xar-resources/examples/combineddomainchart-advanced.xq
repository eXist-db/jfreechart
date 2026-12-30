xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The prices of a share above the traded volume.
 : Charts above each other, with the same domain axis.
 : There is a chart for each dataset of the CombinedDataset, in the same order, with its own configuration.
 : The weight is the size compared to the other charts.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>CombinedDomainChart</title>
        <legend>false</legend>
        <chart type="CandlestickChart" weight="3">
            <timeAxisLabel>Date</timeAxisLabel>
            <valueAxisLabel>Price</valueAxisLabel>
            <dateFormat>d-M</dateFormat>
            <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
            <domainGridlinesVisible>true</domainGridlinesVisible>
            <rangeGridlinesVisible>true</rangeGridlinesVisible>
        </chart>
        <chart type="TimeSeriesBarChart">
            <valueAxisLabel>Volume</valueAxisLabel>
            <seriesColors>gray</seriesColors>
            <domainGridlinesVisible>true</domainGridlinesVisible>
            <rangeGridlinesVisible>true</rangeGridlinesVisible>
        </chart>
    </configuration>

return
    jfreechart:stream-render("CombinedDomainChart", $config, doc("pricevolumedata.xml"))
