#!/bin/bash
set -eu
cd -- "$(dirname -- "$0")/.."
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
b="$PWD/1.8.1/data/.minecraft"
tmp=$(mktemp -d)
pid=
stop_server(){
    if [[ -n "$pid" ]]; then
        kill -TERM "$pid" 2>/dev/null || true
        wait "$pid" || true
        pid=
    fi
}
trap 'stop_server; rm -rf "$tmp"' EXIT
cp="$tmp:${SCP_EFFECTS_JAR:-$PWD/scp-beta/EffectsBeta.jar}:$b/bin/minecraft.jar:$b/mods/industrialcraft-2-client_1.23.jar:${SCP_TEST_JAR:-$b/mods/SCPBeta.jar}:${FLAN_TEST_JAR:-$b/mods/FlanBeta.jar}:$PWD/keyboard/linux/lwjgl.jar:$PWD/keyboard/linux/lwjgl_util.jar:$b/bin/jinput.jar"
javac -XDignore.symbol.file -encoding UTF-8 -cp "$cp" -d "$tmp" server/*.java server/test/*.java
java -cp "$cp" HeadlessIC2 "$tmp"
java -Xmx1G -cp "$cp" Rooms "$tmp/rooms"
java -Xmx1G -cp "$cp" IndustrialCheck ores "$tmp/ores"
for phase in first restart; do
    java -Xmx1G -cp "$cp" TestServer 127.0.0.1 0 "$tmp/map" >"$tmp/log" 2>&1 &
    pid=$!
    for attempt in {1..100}; do
        if grep -q '^SCPBeta 0.18' "$tmp/log"; then break; fi
        sleep .1
    done
    port=$(sed -n 's/^SCPBeta 0.18 | 127.0.0.1:\([0-9]*\) .*/\1/p' "$tmp/log")
    if [[ "$phase" == first ]]; then extra=(); else extra=(restart); fi
    java -cp "$cp" Check "$port" "${extra[@]}" || { cat "$tmp/log"; exit 1; }
    if [[ "$phase" == first && "${CHECK_TIMEOUT:-0}" == 1 ]]; then
        java -cp "$cp" LoginTimeout "$port"
    fi
    java -cp "$cp" IndustrialCheck "$port" "$phase" || { cat "$tmp/log"; exit 1; }
    if grep -Fq 'test+& only' "$tmp/log"; then echo 'Login command leaked to log'; exit 1; fi
    stop_server
    if grep -Eq 'Exception|Error' "$tmp/log"; then cat "$tmp/log"; exit 1; fi
done
