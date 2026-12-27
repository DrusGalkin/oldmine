#!/bin/bash
set -eu
cd "$(dirname "$0")"
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
javac -encoding UTF-8 -XDignore.symbol.file -d "$tmp" Build.java Russian.java
java -cp "$tmp" Build "$tmp"
