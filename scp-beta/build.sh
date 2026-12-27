#!/bin/bash
set -eu
cd "$(dirname "$0")"
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
mkdir -p out
cp="../1.8.1/data/.minecraft/bin/minecraft.jar:../keyboard/linux/lwjgl.jar"
javac -encoding UTF-8 -cp "$cp" -d out mod_SCPBeta.java SCPCommands.java SCPEffects.java SCPInventory.java SCPMobs.java SCPThreats.java SCPLegacy.java SCPFacility.java SCPExtras.java SCPRooms.java SCPItems.java ShyGuy.java PocketMaze.java Anomalies.java SCPRuins.java SCPVendor.java SCPCandle.java SCPDecor.java SCPFauna.java Coffee.java SCPLake.java
javac -cp "out:$cp" Atlas.java Test.java
java -Djava.awt.headless=true Atlas
java -cp "out:.:$cp" Test
jar cf SCPBeta.jar -C out .
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
javac -encoding UTF-8 -XDignore.symbol.file -cp "$cp" -d "$temp" compat/*.java
java -cp "$temp:$cp" BuildEffects "$temp"
(cd "$temp"; jar cf effects.jar wd.class sz.class aam.class iw.class EffectRules.class aao.class)
cp "$temp/effects.jar" EffectsBeta.jar
