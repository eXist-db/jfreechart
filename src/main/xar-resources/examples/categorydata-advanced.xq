(:
 : SPDX-FileCopyrightText: 2010 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A bar chart with horizontal bars, a fixed range, own colors, and the value next to each bar.
 : The categoryItemLabelGeneratorParameter is the pattern of the labels: {2} is the value.
 :)
import module namespace  jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config := 
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <orientation>Horizontal</orientation>
        <height>500</height>
        <width>700</width>
        <title>BarChart</title>
        <rangeLowerBound>0.0</rangeLowerBound>
        <rangeUpperBound>100.0</rangeUpperBound>
        <categoryItemLabelGeneratorClass>org.jfree.chart.labels.StandardCategoryItemLabelGenerator</categoryItemLabelGeneratorClass>
        <categoryItemLabelGeneratorParameter>- {{2}}</categoryItemLabelGeneratorParameter>
        <seriesColors>orange,blue</seriesColors>
    </configuration>

return
    jfreechart:stream-render( "BarChart", $config, doc( 'categorydata-advanced.xml' ) )
