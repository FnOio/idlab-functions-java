#!/usr/bin/env bash

# Copies the FnO descriptions of the RML-FNML functions (rml-fn:) into the jar.
#   ./sync-rml-fn.sh           copy the published file to src/main/resources/fno/rml-fn.ttl
#   ./sync-rml-fn.sh --check   check that the copy is the published file
# Exit code 0: copied or matching; 1: invalid arguments or differing; 2: the download failed.

set -e
cd "$(dirname "$0")"

LOCAL=src/main/resources/fno/rml-fn.ttl
URL=https://kg-construct.github.io/rml-fnml/functions/rml-fn.ttl

if [ $# -gt 1 ] || { [ $# -eq 1 ] && [ "$1" != --check ]; }; then
	echo 'Invoke as ./sync-rml-fn.sh or ./sync-rml-fn.sh --check'
	exit 1
fi

PUBLISHED=$(mktemp)
trap 'rm -f "$PUBLISHED"' EXIT
if ! curl -fsSL -o "$PUBLISHED" "$URL"; then
	echo "Downloading $URL failed."
	exit 2
fi

if [ "$1" = --check ]; then
	# Line endings depend on the checkout, so they are ignored.
	if diff -u --strip-trailing-cr --label "$URL" --label "$LOCAL" "$PUBLISHED" "$LOCAL"; then
		echo "$LOCAL is the published file."
	else
		echo
		echo "$LOCAL differs from the published file: run ./sync-rml-fn.sh."
		exit 1
	fi
else
	cp "$PUBLISHED" "$LOCAL"
	echo "Copied $URL to $LOCAL."
fi
