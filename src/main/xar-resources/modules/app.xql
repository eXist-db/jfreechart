xquery version "3.0";
(:
 : SPDX-FileCopyrightText: 2014 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :)

module namespace app="http://exist-db.org/showcase/jfreechart/templates";

import module namespace templates="http://exist-db.org/xquery/html-templating" ;
import module namespace config="http://exist-db.org/showcase/jfreechart/config" at "config.xqm";

(: The image types that can be selected, the first one is the default. SVGZ is compressed SVG. :)
declare variable $app:image-types := ("svgz", "png", "jpg");

(:~
 : Shows links to switch the image type of the charts.
 :
 : @param $imageType value of the request parameter with the same name
 :)
declare
    %templates:default("imageType", "")
function app:image-types($node as node(), $model as map(*), $imageType as xs:string) {
    <nav class="btn-group" aria-label="Image type">
        {
            for $type in $app:image-types
            let $selected := $type eq app:image-type($imageType)
            return
                <a href="?imageType={$type}" class="btn btn-outline-primary{if ($selected) then " active" else ()}">
                    {
                        if ($selected) then attribute aria-current { "true" } else (),
                        if ($type eq "svgz") then "SVG" else upper-case($type)
                    }
                </a>
        }
    </nav>
};

(:~
 : Replaces each link to a query by its chart, sorted by name.
 :
 : The browser loads a chart when it is almost visible. It needs the size for this, all examples have the same one.
 :
 : @param $imageType value of the request parameter with the same name
 :)
declare
    %templates:default("imageType", "")
function app:charts($node as node(), $model as map(*), $imageType as xs:string) {
    <div id="{$node/@id}" class="{$node/@class}">
        {
            for $link in $node/*:a
            let $name := normalize-space($link)
            order by lower-case($name)
            return
                <figure class="chart card" data-type="{app:data-type($link/@data-xml)}">
                    <img class="card-img-top" src="{$link/@href}?imageType={app:image-type($imageType)}" alt="{$name}"
                        width="700" height="500" loading="lazy"/>
                    <figcaption class="card-body">
                        <span class="chart-name" tabindex="0" data-bs-toggle="tooltip"
                            title="{substring-after($link/@href, "/")}">{$name}</span>
                        <a class="show-source btn btn-sm btn-outline-primary"
                            href="{replace($link/@href, "^examples/", "sources/")}">Query</a>
                        <a class="show-source show-data btn btn-sm btn-outline-primary" href="{$link/@data-xml}">Data</a>
                        <a class="show-source btn btn-sm btn-outline-primary" href="options.xml#{$link/@data-chart}">Options</a>
                    </figcaption>
                </figure>
        }
    </div>
};

(:~
 : Get the type of the data of a chart, this is the name of the root element.
 :)
declare %private function app:data-type($path as xs:string) as xs:string {
    local-name(doc($config:app-root || "/" || $path)/*)
};

(:~
 : Get the requested image type, or the default when it cannot be selected.
 :)
declare %private function app:image-type($requested as xs:string) as xs:string {
    ($app:image-types[. eq $requested], $app:image-types)[1]
};
