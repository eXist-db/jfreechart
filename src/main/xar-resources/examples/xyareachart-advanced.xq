xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2014 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two series of numbers, as areas.
 : Shows the options for the range, the ticks and the grid lines of both axes.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <orientation>Vertical</orientation>
        <height>500</height>
        <width>700</width>
        <title>XYAreaChart</title>
        <!--rangeLowerBound>0</rangeLowerBound>
        <rangeUpperBound>10</rangeUpperBound-->
        <!--domainLowerBound>0</domainLowerBound>
        <domainUpperBound>10</domainUpperBound-->
        <rangeAxisLabel>Y</rangeAxisLabel>
        <domainAxisLabel>X</domainAxisLabel>
        <legend>true</legend>
        <rangeIntegerTickUnits>true</rangeIntegerTickUnits>
        <domainIntegerTickUnits>true</domainIntegerTickUnits>
        <domainGridlinesVisible>false</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <domainZeroBaselineVisible>false</domainZeroBaselineVisible>
        <rangeZeroBaselineVisible>true</rangeZeroBaselineVisible>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <rangeAutoRangeIncludesZero>true</rangeAutoRangeIncludesZero>
    </configuration>

return
    jfreechart:stream-render( "XYAreaChart", $config, doc("xydata-xyareachart.xml"))
