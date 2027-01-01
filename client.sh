#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
base=$PWD
root="$base/local"
profile=vanilla
case "${1:-}" in
    --realmite) profile=realmite ;;
    '') ;;
    *) echo "Usage: ./client.sh [--realmite]" >&2; exit 2 ;;
esac
jdk=${OLDMINE_JAVA_HOME:-${JAVA_HOME:-}}
if [[ -z "$jdk" && -x "$HOME/.local/opt/oldmine-java8/bin/java" ]]; then
    jdk="$HOME/.local/opt/oldmine-java8"
fi
if [[ -n "$jdk" ]]; then export PATH="$jdk/bin:$PATH"; fi
if ! java -version 2>&1 | grep -q 'version "1\.8\.'; then
    echo "Java 8 required. Set OLDMINE_JAVA_HOME to the JDK 8 directory." >&2
    exit 1
fi
instance="$root/$profile"
game="$instance/.minecraft"
mkdir -p "$game/resources"
exec 9>"$instance/client.lock"
flock -n 9 || { echo "Profile already in use: $profile" >&2; exit 1; }
python3 prepare.py
cp=
while IFS= read -r name; do
    cp="${cp:+$cp:}$root/cache/$name"
done < "$root/classpath.txt"
extra=()
if [[ $profile == realmite ]]; then
    build=$(mktemp -d "$root/build-XXXXXXXX")
    trap 'rm -rf -- "$build"' EXIT
    mkdir "$build/classes"
    javac -encoding UTF-8 -cp "$cp" -d "$build/classes" src/*.java
    java -Djava.awt.headless=true -cp "$build/classes" RealmiteArt "$game/resources/icons" "$build/classes/armor"
    echo 'Premain-Class: RealmiteAgent' > "$build/manifest.mf"
    jar cfm "$build/realmite.jar" "$build/manifest.mf" -C "$build/classes" .
    mv "$build/realmite.jar" "$root/realmite.jar"
    rm -rf -- "$build"
    trap - EXIT
    extra+=("-javaagent:$root/realmite.jar")
    cp="$cp:$root/realmite.jar"
fi
cd "$game"
export XMODIFIERS=@im=none
exec java "${extra[@]}" -Xms128m -Xmx768m -Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=1 \
    "-Djava.library.path=$root/natives/linux" "-Duser.home=$instance" \
    "-Dminecraft.applet.TargetDirectory=$game" -cp "$cp" \
    net.minecraft.launchwrapper.Launch AlphaTest 0 --gameDir "$game" --assetsDir "$game/resources" \
    >"$instance/stdout.log" 2>"$instance/stderr.log"
