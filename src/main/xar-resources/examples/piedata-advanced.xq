(:
 : SPDX-FileCopyrightText: 2010 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A pie chart with own labels, and a color for each section.
 : The pieSectionLabel is the pattern of the labels: {0} is the key, {1} the value and {2} the percentage.
 :)
import module namespace  jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config := 
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <orientation>Horizontal</orientation>
        <height>500</height>
        <width>700</width>
        <title>PieChart</title>
        <pieSectionLabel>{{0}} - {{1}} ({{2}})</pieSectionLabel>
        <sectionColors>Java; orange; C++; green; PHP; blue; Python; black</sectionColors>
        <sectionColorsDelimiter>;</sectionColorsDelimiter>
    </configuration>

return
    jfreechart:stream-render( "PieChart", $config, doc( 'piedata-advanced.xml' ) )
