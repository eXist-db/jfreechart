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

# each of the examples must stream an image
for file in "$examples"/*.xq; do
    name="$(basename "$file")"
    result="$(fetch "$app/examples/$name")"
    if [[ "$result" == "200 image/png"* ]] && [[ "$(head -c 8 "$tmp/body" | od -An -tx1 | tr -d ' \n')" == 89504e470d0a1a0a ]]; then
        echo "ok      $name"
    else
        fail "$name: $result"
        head -c 2000 "$tmp/body" 2>/dev/null || true
        echo
    fi

    if [[ "$name" == *-advanced.xq ]] && ! grep -q "examples/$name" "$tmp/index.html"; then
        fail "$name is not on index.html"
    fi
done

exit "$failed"
