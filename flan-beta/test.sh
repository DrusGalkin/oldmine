#!/bin/bash
set -eu
cd "$(dirname "$0")"
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
t=$(mktemp -d)
echo "Test directory $t"
b="$t/1.8.1/data/.minecraft"
mkdir -p "$b/mods" "$t/keyboard"
cp -r ../1.8.1/data/.minecraft/{resources,bin,config} "$b"
cp -r ../keyboard/linux "$t/keyboard/"
cp FlanBeta.jar "$b/mods/"
javac -d "$t" TestPack.java
java -Djava.awt.headless=true -cp "$t" TestPack "$b"
for jar in ../1.8.1/data/.minecraft/mods/industrial*.jar; do if [[ -f "$jar" ]]; then cp "$jar" "$b/mods/"; fi; done
sed 's@exec bash "$PWD/../../keyboard/touchpad.sh"@exec@;s@$PWD/../../ru/@$runtime/@;s@$PWD/../../scp-beta/@$runtime/@' ../launch.sh > "$t/launch.sh"
chmod +x "$t/launch.sh"
sed '/CheckWorld world=new CheckWorld/i\            new mod_FlanCheck().OnTickInGUI(partial,mc,screen);' ../scp-beta/mod_RoomCheck.java > "$t/mod_RoomCheck.java"
cd ../scp-beta
sed "s@^d=.*@d=$t@;s@:SCPBeta.jar\"@:SCPBeta.jar:$t/1.8.1/data/.minecraft/mods/FlanBeta.jar\"@;s@mod_SCPCheck.java mod_RoomCheck.java@mod_SCPCheck.java $t/mod_RoomCheck.java ../flan-beta/mod_FlanCheck.java@;s@mod_SCPCheck.class mod_RoomCheck@mod_SCPCheck.class mod_FlanCheck*.class mod_RoomCheck@" integration.sh > "$t/run.sh"
timeout -k 4 55 bash "$t/run.sh"
grep -E 'IC2 PASS|BOUNDS PASS|local PNG|SURVIVAL PASS|CATALOG PASS|FLAN |TABS PASS|Error|Exception' "$t/check.log" |tail -12
grep -q "IC2 PASS" "$t/check.log" || exit 1
grep -q "IC2 TAB PASS" "$t/check.log" || exit 1
grep -q "CATALOG PASS" "$t/check.log" && grep -q "WEAPONS TAB PASS" "$t/check.log" && grep -q "FLAN PASS" "$t/check.log" && grep -q 'TABS PASS' "$t/check.log" || exit 1
grep -q "BOUNDS PASS" "$t/check.log" && grep -q "FlanBeta local PNG: 2 icons, 1 armor layers" "$t/check.log" || exit 1
