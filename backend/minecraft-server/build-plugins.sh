#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

javac_bin=javac
jar_bin=jar
if [[ -n ${JAVA_HOME:-} ]]; then
    javac_bin="$JAVA_HOME/bin/javac"
    jar_bin="$JAVA_HOME/bin/jar"
elif [[ -x "$HOME/.local/opt/oldmine-java8/bin/javac" ]]; then
    javac_bin="$HOME/.local/opt/oldmine-java8/bin/javac"
    jar_bin="$HOME/.local/opt/oldmine-java8/bin/jar"
fi

build_dir=$(mktemp -d)
trap 'rm -rf "$build_dir"' EXIT
mkdir -p plugins "$build_dir/auth" "$build_dir/carry"

"$javac_bin" -encoding UTF-8 -source 7 -target 7 -Xlint:-options -cp mcpc-plus-191.jar \
    -d "$build_dir/auth" plugin-src/auth/oldmine/*.java
"$javac_bin" -encoding UTF-8 -source 7 -target 7 -Xlint:-options -cp "mcpc-plus-191.jar:$build_dir/auth" \
    -d "$build_dir/carry" plugin-src/carry/oldmine/*.java

"$jar_bin" cf "$build_dir/OldmineAuth.jar" -C "$build_dir/auth" . -C plugin-src/auth plugin.yml
"$jar_bin" cf "$build_dir/OldmineCarry.jar" -C "$build_dir/carry" . -C plugin-src/carry plugin.yml
cp "$build_dir/"*.jar plugins/
