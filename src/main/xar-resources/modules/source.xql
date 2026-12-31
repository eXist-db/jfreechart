xquery version "3.1";
(:
 : SPDX-FileCopyrightText: 2026 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :)

(:~
 : Returns the text of an example query, without running it.
 :
 : The name is set by controller.xql as an attribute of the request, a browser cannot set it. Only the queries that have
 : a link on the page are available.
 :)
import module namespace config="http://exist-db.org/showcase/jfreechart/config" at "config.xqm";

declare namespace output="http://www.w3.org/2010/xslt-xquery-serialization";

declare option output:method "text";
declare option output:media-type "text/plain";

let $requested := "examples/" || request:get-attribute("source")
let $path := doc($config:app-root || "/index.html")//*:a/@href[. = $requested]/string()
return
    if (exists($path)) then (
        response:set-header("X-Content-Type-Options", "nosniff"),
        util:binary-to-string(util:binary-doc($config:app-root || "/" || $path[1]))
    )
    else (
        response:set-status-code(404),
        "Query not found"
    )
