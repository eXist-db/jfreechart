xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :
 : How the profit follows from the sales and the costs.
 : Each value is added to the previous ones, the last one must be the total.
 :)

import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";
import module namespace request = "http://exist-db.org/xquery/request";

let $config :=
    <configuration>
        <imageType>{request:get-parameter("imageType", "svgz")}</imageType>
        <height>500</height>
        <width>700</width>
        <title>WaterfallChart</title>
        <orientation>Vertical</orientation>
        <categoryAxisLabel>Result</categoryAxisLabel>
        <valueAxisLabel>Amount</valueAxisLabel>
        <rangeGridlinesVisible>true</rangeGridlinesVisible>
    </configuration>

return
    jfreechart:stream-render("WaterfallChart", $config, doc("waterfalldata.xml"))
