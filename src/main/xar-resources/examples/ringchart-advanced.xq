xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2014 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A pie chart with a hole in the middle.
 : The shadow, the background and the outlines are turned off.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <orientation>Vertical</orientation>
        <height>500</height>
        <width>700</width>
        <title>RingChart</title>
        <pieShadowColor>null</pieShadowColor>
        <plotBackgroundColor>null</plotBackgroundColor>
        <outlineVisible>false</outlineVisible>
        <pieSectionOutlinesVisible>false</pieSectionOutlinesVisible>
        <foregroundAlpha>0.9f</foregroundAlpha>
        <legend>false</legend>
    </configuration>

return
    jfreechart:stream-render( "RingChart", $config, doc("piedata-ringchart.xml"))
