xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2014 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : Two series of points, that are not connected by lines.
 : The dotWidth and dotHeight set the size of the points, the margins add space around them.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <orientation>Vertical</orientation>
        <height>500</height>
        <width>700</width>
        <title>ScatterPlot</title>
        <!--rangeLowerBound>0</rangeLowerBound-->
        <!--rangeUpperBound>3</rangeUpperBound-->
        <!--domainLowerBound>0</domainLowerBound-->
        <!--domainUpperBound>4</domainUpperBound-->
        <rangeAxisLabel>Y</rangeAxisLabel>
        <domainAxisLabel>X</domainAxisLabel>
        <legend>true</legend>
        <foregroundAlpha>0.50f</foregroundAlpha>
        <rangeLowerMargin>0.55</rangeLowerMargin>
        <rangeUpperMargin>0.55</rangeUpperMargin>
        <domainLowerMargin>0.3</domainLowerMargin>
        <domainUpperMargin>0.3</domainUpperMargin>
        <rangeIntegerTickUnits>true</rangeIntegerTickUnits>
        <domainIntegerTickUnits>true</domainIntegerTickUnits>
        <domainGridlinesVisible>true</domainGridlinesVisible>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
        <domainZeroBaselineVisible>true</domainZeroBaselineVisible>
        <rangeZeroBaselineVisible>true</rangeZeroBaselineVisible>
        <domainAutoRangeIncludesZero>false</domainAutoRangeIncludesZero>
        <rangeAutoRangeIncludesZero>false</rangeAutoRangeIncludesZero>
        <dotHeight>25</dotHeight>
        <dotWidth>20</dotWidth>
    </configuration>

return
    jfreechart:stream-render( "ScatterPlot", $config, doc("xydata.xml"))
