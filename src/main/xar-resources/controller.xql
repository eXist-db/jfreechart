xquery version "3.0";
(:
 : SPDX-FileCopyrightText: 2014 The eXist-db Project
 : SPDX-License-Identifier: LGPL-2.1-or-later
 :)

declare variable $exist:path external;
declare variable $exist:resource external;
declare variable $exist:controller external;
declare variable $exist:prefix external;
declare variable $exist:root external;

(:
    Only these resources are available. All others are rejected, because eXist-db would resolve a path like
    "examples/../../../data.xml" to a document outside of this application.
:)
declare variable $local:resources := "^/(icon\.png|options\.xml|examples/[a-z-]+\.(xq|xml)|resources/(css|images|js)/[a-z-]+\.(css|js|png))$";

(: The text of an example query: a name without a path. The module checks that the query is in examples.xml. :)
declare variable $local:sources := "^/sources/([a-z-]+\.xq)$";

(: Other parameters, like _query and _xsl, have a meaning for eXist-db :)
declare variable $local:parameters := "imageType";

declare function local:is-allowed() as xs:boolean {
    request:get-method() = ("GET", "HEAD")
    and (every $name in request:get-parameter-names() satisfies $name = $local:parameters)
    and ($exist:path = ("", "/", "/index.html") or matches($exist:path, $local:resources)
        or matches($exist:path, $local:sources))
};

if (not(local:is-allowed())) then (
    response:set-status-code(404),
    <p>Page not found</p>
)
else if ($exist:path eq '') then
    <dispatch xmlns="http://exist.sourceforge.net/NS/exist">
        <!-- one slash at the start: a browser reads "//name/" as the address of another server -->
        <redirect url="{replace(request:get-uri(), "^/+", "/")}/"/>
    </dispatch>
    
else if ($exist:path eq "/") then
    (: redirect the root path to the page :)
    <dispatch xmlns="http://exist.sourceforge.net/NS/exist">
        <redirect url="index.html"/>
    </dispatch>
else if (ends-with($exist:resource, ".html")) then
    (: the html page is run through view.xql to expand templates :)
    <dispatch xmlns="http://exist.sourceforge.net/NS/exist">
        <view>
            <forward url="{$exist:controller}/modules/view.xql"/>
        </view>
    </dispatch>
else if (matches($exist:path, $local:sources)) then
    (: show the query, instead of running it :)
    <dispatch xmlns="http://exist.sourceforge.net/NS/exist">
        <forward url="{$exist:controller}/modules/source.xql">
            <set-attribute name="source" value="{replace($exist:path, $local:sources, "$1")}"/>
        </forward>
    </dispatch>
else
    (: the other resources are passed through :)
    (: not cached by eXist-db: it would skip the checks above for the next request, that can have other parameters :)
    <dispatch xmlns="http://exist.sourceforge.net/NS/exist"/>
