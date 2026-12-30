xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The prices of a share for each day, as lines from the lowest to the highest price.
 : The data is an OHLCDataset, the same as for the CandlestickChart.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>HighLowChart</title>
        <timeAxisLabel>Date</timeAxisLabel>
        <valueAxisLabel>Price</valueAxisLabel>
        <dateFormat>d-M</dateFormat>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
        <lineWidth>2</lineWidth>
        <seriesColors>blue</seriesColors>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
    </configuration>

return
    jfreechart:stream-render("HighLowChart", $config, doc("ohlcdata.xml"))
