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
declare variable $local:resources := "^/(icon\.png|examples/[a-z-]+\.(xq|xml)|resources/(css|images|js)/[a-z-]+\.(css|js|png))$";

(: Other parameters, like _query and _xsl, have a meaning for eXist-db :)
declare variable $local:parameters := "imageType";

declare function local:is-allowed() as xs:boolean {
    request:get-method() = ("GET", "HEAD")
    and (every $name in request:get-parameter-names() satisfies $name = $local:parameters)
    and ($exist:path = ("", "/", "/index.html") or matches($exist:path, $local:resources))
};

if (not(local:is-allowed())) then (
    response:set-status-code(404),
    <p>Page not found</p>
)
else if ($exist:path eq '') then
    <dispatch xmlns="http://exist.sourceforge.net/NS/exist">
        <redirect url="{request:get-uri()}/"/>
    </dispatch>
    
else if ($exist:path eq "/") then
    (: forward root path to index.xql :)
    <dispatch xmlns="http://exist.sourceforge.net/NS/exist">
        <redirect url="index.html"/>
    </dispatch>
else if (ends-with($exist:resource, ".html")) then
    (: the html page is run through view.xql to expand templates :)
    <dispatch xmlns="http://exist.sourceforge.net/NS/exist">
        <view>
            <forward url="{$exist:controller}/modules/view.xql"/>
        </view>
		<error-handler>
			<forward url="{$exist:controller}/error-page.html" method="get"/>
			<forward url="{$exist:controller}/modules/view.xql"/>
		</error-handler>
    </dispatch>
else
    (: the other resources are passed through :)
    (: not cached by eXist-db: it would skip the checks above for the next request, that can have other parameters :)
    <dispatch xmlns="http://exist.sourceforge.net/NS/exist"/>
