#!/usr/bin/env bash
#
# Checks the example application of an installed XAR, in a running eXist-db.
#
# Usage: check-app.sh [URL of eXist-db]

set -euo pipefail

base="${1:-http://localhost:8080/exist}"
app="$base/apps/jfreechart"
examples="$(cd "$(dirname "$0")/../../main/xar-resources/examples" && pwd)"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT

failed=0

fail() {
    echo "FAILED  $1"
    failed=1
}

# download a page, and print the HTTP status and content type
fetch() {
    curl --silent --location --compressed --max-time 60 --output "$tmp/body" \
        --write-out '%{http_code} %{content_type}' "$1" || true
}

# the title is filled in by the HTML Templating Library
result="$(fetch "$app/index.html")"
if [[ "$result" == 200\ * ]] && grep -q '<title[^>]*>JFreechart</title>' "$tmp/body"; then
    echo "ok      index.html"
    cp "$tmp/body" "$tmp/index.html"
else
    fail "index.html: $result"
    head -c 2000 "$tmp/body" 2>/dev/null || true
    exit 1
fi

# the stylesheets, scripts and images of the page, the examples are checked below
tags="$(grep -oE '<(link|script|img)[^>]*' "$tmp/index.html" | grep -v 'src="examples/')"
while read -r tag; do
    resource="$(sed -nE 's/.* (href|src)="([^"]+)".*/\2/p' <<< "$tag")"
    integrity="$(sed -nE 's/.* integrity="sha384-([^"]+)".*/\1/p' <<< "$tag")"
    case "$resource" in
        "") continue ;;
        https://*) result="$(fetch "$resource")" ;;
        *) result="$(fetch "$app/$resource")" ;;
    esac
    if [[ "$result" != 200\ * ]]; then
        fail "$resource: $result"
    elif [[ "$resource" == https://* && "$(openssl dgst -sha384 -binary "$tmp/body" | base64)" != "$integrity" ]]; then
        fail "$resource does not match its integrity attribute"
    else
        echo "ok      $resource"
    fi
done <<< "$tags"

# the charts are sorted by name, and all have a data type
names="$(sed -nE 's/.* alt="([^"]+)" width.*/\1/p' <<< "$(sed 's/<img/\
<img/g' "$tmp/index.html")" | tr '[:upper:]' '[:lower:]')"
if [[ -n "$names" ]] && LC_ALL=C sort -c <<< "$names" && ! grep -q 'data-type=""' "$tmp/index.html"; then
    echo "ok      names and data types"
else
    fail "names or data types"
fi

# the page must use the selected image type for all charts
for type in "" svgz png jpg; do
    result="$(fetch "$app/index.html${type:+?imageType=$type}")"
    charts="$(grep -oE 'src="examples/[^"]*"' "$tmp/body" || true)"
    if [[ "$result" == 200\ * && -n "$charts" ]] && ! grep -qv "?imageType=${type:-svgz}\"" <<< "$charts"; then
        echo "ok      index.html with ${type:-the default image type}"
    else
        fail "index.html with $type: $result"
    fi
done

# each of the examples must stream an image
for file in "$examples"/*.xq; do
    name="$(basename "$file")"

    result="$(fetch "$app/examples/$name?imageType=png")"
    if [[ "$result" == "200 image/png"* ]] && [[ "$(head -c 8 "$tmp/body" | od -An -tx1 | tr -d ' \n')" == 89504e470d0a1a0a ]]; then
        echo "ok      $name as png"
    else
        fail "$name as png: $result"
        head -c 2000 "$tmp/body" 2>/dev/null || true
        echo
    fi

    result="$(fetch "$app/examples/$name?imageType=jpg")"
    if [[ "$result" == "200 image/jpeg"* ]] && [[ "$(head -c 3 "$tmp/body" | od -An -tx1 | tr -d ' \n')" == ffd8ff ]]; then
        echo "ok      $name as jpg"
    else
        fail "$name as jpg: $result"
        head -c 2000 "$tmp/body" 2>/dev/null || true
        echo
    fi

    # the default is compressed SVG
    result="$(fetch "$app/examples/$name")"
    if [[ "$result" == "200 image/svg+xml"* ]] && grep -q '<svg' "$tmp/body"; then
        echo "ok      $name as svg"
    else
        fail "$name as svg: $result"
        head -c 2000 "$tmp/body" 2>/dev/null || true
        echo
    fi

    # the page reserves space for images of this size
    if [[ "$name" == *-advanced.xq ]] && ! { grep -q '"width": 700' "$file" && grep -q '"height": 500' "$file"; }; then
        fail "$name is not 700 x 500"
    fi

    if [[ "$name" == *-advanced.xq ]] && ! grep -q "examples/$name" "$tmp/index.html"; then
        fail "$name is not on index.html"
    fi
done

# the data that is shown for a chart must be the data that its query uses
while IFS=$'\t' read -r name data; do
    result="$(fetch "$app/examples/$data")"
    if ! grep -qE "doc\( *[\"']${data}[\"'] *\)" "$examples/$name"; then
        fail "$name does not use $data"
    elif [[ "$result" == "200 application/xml"* ]] && grep -q 'Dataset' "$tmp/body"; then
        echo "ok      $data for $name"
    else
        fail "$data for $name: $result"
    fi
done < <(tr -d '\n' < "$tmp/index.html" | grep -oE '<figure.*</figure>' | sed 's/<\/figure>/\
/g' | sed -nE 's/.*src="examples\/([^"?]+)[^"]*".*href="examples\/([^"]+)".*/\1\t\2/p' | sed 's/\\t/\t/')

# the text of each query on the page can be shown, and is not changed
for file in "$examples"/*-advanced.xq; do
    name="$(basename "$file")"
    result="$(fetch "$app/sources/$name")"
    if ! grep -q "href=\"sources/$name\"" "$tmp/index.html"; then
        fail "sources/$name is not on index.html"
    elif [[ "$result" == "200 text/plain"* ]] && cmp -s "$file" "$tmp/body"; then
        echo "ok      sources/$name"
    else
        fail "sources/$name: $result"
    fi
done

# the options that are shown for a chart
result="$(fetch "$app/options.xml")"
if [[ "$result" == "200 application/xml"* ]]; then
    cp "$tmp/body" "$tmp/options.xml"
    for file in "$examples"/*-advanced.xq; do
        name="$(basename "$file")"
        type="$(sed -nE 's/.*stream-render\("([A-Za-z0-9]+)".*/\1/p' "$file")"
        if grep -q "href=\"options.xml#$type\"" "$tmp/index.html" && grep -qE "[> ]${type}[< ]" "$tmp/options.xml"; then
            echo "ok      options of $type for $name"
        else
            fail "options of $type for $name"
        fi
    done
else
    fail "options.xml: $result"
fi

# it must not be possible to get other documents, or to use the parameters of eXist-db
while read -r path; do
    result="$(curl --silent --path-as-is --max-time 60 --output "$tmp/body" --write-out '%{http_code}' "$app/$path" || true)"
    if [[ "$result" == 40[034] ]]; then
        echo "ok      rejected $path"
    else
        fail "$path is not rejected: $result"
    fi
done <<'EOF'
examples
examples/
examples/../repo.xml
examples/%2e%2e/repo.xml
examples/..%2frepo.xml
examples/%252e%252e/repo.xml
examples/../../../system/config/db/collection.xconf
examples/%2e%2e/%2e%2e/%2e%2e/system/config/db/collection.xconf
examples/..%2f..%2f..%2fsystem%2fconfig%2fdb%2fcollection.xconf
resources/css/../../repo.xml
%2e%2e/jfreechart/repo.xml
examples/../index.html
repo.xml
controller.xql
modules/view.xql
templates/page.html
examples/salesdata.xml?_xsl=/db/apps/jfreechart/repo.xml
examples/salesdata.xml?_query=1
examples/areachart-advanced.xq?_source=yes
index.html?_query=1
sources
sources/
sources/piedata.xq
sources/unknown.xq
sources/salesdata.xml
sources/pre-install.xq
sources/view.xql
sources/config.xqm
sources/../repo.xml
sources/../controller.xql
sources/../modules/source.xql
sources/%2e%2e/modules/view.xql
sources/..%2fpre-install.xq
sources/%2e%2e%2fpre-install.xq
sources/%252e%252e/pre-install.xq
sources/examples/areachart-advanced.xq
sources/areachart-advanced.xq%00.xml
sources/areachart-advanced.xq%0a
sources/areachart-advanced.xq/
sources/areachart-advanced.xq?source=view.xql
sources/areachart-advanced.xq?_source=yes
sources/areachart-advanced.xq?_query=1
options
options.xml/
options.xml/../repo.xml
options.xml%00.png
options.xml%0a
optionsxxml
examples/options.xml
examples.xml
examples/../examples.xml
examples/../options.xml
options.xml?_query=1
options.xml?_xsl=/db/apps/jfreechart/repo.xml
options.xml?chart=AreaChart
modules/source.xql
modules/source.xql?source=areachart-advanced.xq
EOF

result="$(curl --silent --max-time 60 --output /dev/null --write-out '%{http_code}' --header 'Content-Type: application/xml' \
    --data '<query xmlns="http://exist.sourceforge.net/NS/exist"><text>1</text></query>' "$app/examples/salesdata.xml" || true)"
if [[ "$result" == 40[0345] ]]; then
    echo "ok      rejected POST"
else
    fail "POST is not rejected: $result"
fi

# a redirect must stay on this server, also when the path starts with two slashes
path="/${app#*://*/}"
location="$(curl --silent --path-as-is --max-time 60 --output /dev/null --write-out '%{redirect_url}' "${app%"$path"}/$path" || true)"
if [[ -z "$location" || "$location" == "${app%"$path"}$path"* ]]; then
    echo "ok      redirect stays on this server"
else
    fail "redirect to $location"
fi

exit "$failed"
