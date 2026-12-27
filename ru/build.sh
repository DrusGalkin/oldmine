#!/bin/bash
set -eu
cd "$(dirname "$0")"
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
cp="../1.8.1/data/.minecraft/bin/minecraft.jar:../keyboard/linux/lwjgl.jar:../scp-beta/SCPBeta.jar"
javac -cp "$cp" -encoding UTF-8 -XDignore.symbol.file -d "$tmp" Build.java Russian.java RecipeGuide.java
java -cp "$tmp" Build "$tmp"
