xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : The flow of energy from the sources to the users.
 : A Sankey diagram.
 : The destinations of a Stage are the sources of the next one, the first Stage is 0.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>FlowChart</title>
        <outlineVisible>false</outlineVisible>
        <seriesColors>gray,orange,gold,blue,red,green,purple</seriesColors>
    </configuration>

return
    jfreechart:stream-render("FlowChart", $config, doc("flowdata.xml"))
