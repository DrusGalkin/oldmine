#!/bin/bash
set -eu
cd "$(dirname "$0")/../.."
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
cp="ru/Russian.jar:scp-beta/EffectsBeta.jar:1.8.1/data/.minecraft/bin/minecraft.jar"
javac -cp "$cp" -d "$temp" scp-beta/tests/CheckSkins.java
java -Djava.awt.headless=true -cp "$temp:$cp" CheckSkins "${@:?Specify player names with both skin and cloak}"
