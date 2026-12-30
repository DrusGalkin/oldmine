#!/bin/bash
set -eu
d=$(cat /tmp/scp-rooms-test)
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
b="$d/1.8.1/data/.minecraft"
cp ../ru/Russian.jar "$d/keyboard/linux/"
cp SCPBeta.jar "$b/mods/"
cp "${SCPNET_TEST_JAR:-../1.8.1/data/.minecraft/mods/SCPNet.jar}" "$b/mods/"
cp EffectsBeta.jar "$d/keyboard/linux/"
sed -i 's@Russian.jar:$bin/minecraft.jar@Russian.jar:$runtime/EffectsBeta.jar:$bin/minecraft.jar@' "$d/launch.sh"
mkdir -p "$b/resources/streaming"
cp records/*.ogg "$b/resources/streaming/"
javac -XDignore.symbol.file -cp "$b/bin/minecraft.jar:$d/keyboard/linux/lwjgl.jar:SCPBeta.jar" -d "$d" mod_SCPCheck.java mod_RoomCheck.java
cd "$d"
jar cf "$b/mods/SCPCheck.jar" mod_SCPCheck.class mod_RoomCheck*.class
./launch.sh >check.log 2>&1
