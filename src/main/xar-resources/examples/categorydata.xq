(:
 : SPDX-FileCopyrightText: 2009 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : A bar chart with only a few options.
 :)
import module namespace  jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config := <configuration>
    <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
    <orientation>Horizontal</orientation>
    <height>500</height>
    <width>500</width>
    <title>BarChart</title>
</configuration>

return
    jfreechart:stream-render("BarChart", $config, doc('categorydata.xml'))
