#!/bin/bash
set -eu
cd "$(dirname "$0")"
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
mkdir -p "$tmp/mod/flanbeta"
javac -encoding UTF-8 -cp "../1.8.1/data/.minecraft/bin/minecraft.jar:../keyboard/linux/lwjgl.jar" -d "$tmp/mod" mod_FlanBeta.java FlanRide.java FlanShop.java FlanMarker.java FlanTextures.java
javac -d "$tmp" Icons.java PackArt.java
java -Djava.awt.headless=true -cp "$tmp" Icons "$tmp/mod/flanbeta/items.png"
cp -r pack/* "$tmp/mod/flanbeta/"
jar cf FlanBeta.jar -C "$tmp/mod" .
