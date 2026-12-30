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
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>Histogram</title>
        <domainAxisLabel>Milliseconds</domainAxisLabel>
        <rangeAxisLabel>Requests</rangeAxisLabel>
        <orientation>Vertical</orientation>
        <legend>true</legend>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <histogramBins>20</histogramBins>
        <foregroundAlpha>0.6</foregroundAlpha>
        <seriesColors>blue,red</seriesColors>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
    </configuration>

return
    jfreechart:stream-render("Histogram", $config, doc("histogramdata.xml"))
