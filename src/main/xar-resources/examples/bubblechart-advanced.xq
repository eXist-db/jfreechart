xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2014 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two series of bubbles: Z is the size of the bubble at position X and Y.
 : The foregroundAlpha makes them transparent, and the margins keep them inside the chart.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <orientation>Vertical</orientation>
        <height>500</height>
        <width>700</width>
        <title>BubbleChart</title>
        <!--rangeLowerBound>0</rangeLowerBound>
        <rangeUpperBound>10</rangeUpperBound-->
        <!--domainLowerBound>0</domainLowerBound>
        <domainUpperBound>10</domainUpperBound-->
        <rangeAxisLabel>Y</rangeAxisLabel>
        <domainAxisLabel>X</domainAxisLabel>
        <legend>true</legend>
        <foregroundAlpha>0.65f</foregroundAlpha>
        <rangeLowerMargin>0.55</rangeLowerMargin>
        <rangeUpperMargin>0.55</rangeUpperMargin>
        <domainLowerMargin>0.3</domainLowerMargin>
        <domainUpperMargin>0.3</domainUpperMargin>
        <rangeIntegerTickUnits>false</rangeIntegerTickUnits>
        <domainIntegerTickUnits>true</domainIntegerTickUnits>
        <domainGridlinesVisible>false</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <domainZeroBaselineVisible>true</domainZeroBaselineVisible>
        <rangeZeroBaselineVisible>true</rangeZeroBaselineVisible>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
    </configuration>

return
    jfreechart:stream-render( "BubbleChart", $config, doc("xyzdata.xml"))
