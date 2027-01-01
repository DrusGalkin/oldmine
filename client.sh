#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
base=$PWD
root="$base/local"
profile=auto
username=${OLDMINE_USERNAME:-}
if [[ -z $username && -f $root/username.txt ]]; then
    username=$(tr -d '\r\n' < "$root/username.txt")
fi
username=${username:-AlphaTest}
while (($#)); do
    case "$1" in
        --vanilla) profile=vanilla ;;
        --realmite) profile=realmite ;;
        --username) username=${2:-}; if (($# > 1)); then shift; fi ;;
        *) echo "Usage: ./client.sh [--realmite|--vanilla] [--username NAME]" >&2; exit 2 ;;
    esac
    shift
done
if [[ ! $username =~ ^[A-Za-z0-9_]{3,16}$ ]]; then
    echo "Expected a nickname of 3-16 letters (A-Z, a-z), digits or underscores." >&2
    exit 2
fi
jdk=${OLDMINE_JAVA_HOME:-${JAVA_HOME:-}}
if [[ -z "$jdk" && -x "$HOME/.local/opt/oldmine-java8/bin/java" ]]; then
    jdk="$HOME/.local/opt/oldmine-java8"
fi
if [[ -n "$jdk" ]]; then export PATH="$jdk/bin:$PATH"; fi
if ! java -version 2>&1 | grep -q 'version "1\.8\.'; then
    echo "Java 8 required. Set OLDMINE_JAVA_HOME to the JDK 8 directory." >&2
    exit 1
fi
donor="$root/DivineRPG.jar"
if [[ $profile == auto ]]; then
    profile=realmite
    if [[ -f $donor ]]; then profile=divine; fi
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
command -v javac >/dev/null || { echo "JDK 8 required" >&2; exit 1; }
build=$(mktemp -d "$root/build-XXXXXXXX")
trap 'rm -rf -- "$build"' EXIT
mkdir "$build/classes"
javac -encoding UTF-8 -cp "$cp" -d "$build/classes" src/*.java
java -Djava.awt.headless=true -cp "$build/classes" RealmiteArt "$game/resources/icons" "$build/classes/armor"
echo 'Premain-Class: RealmiteAgent' > "$build/manifest.mf"
jar cfm "$build/realmite.jar" "$build/manifest.mf" -C "$build/classes" .
agent="$instance/alpha.jar"
mv "$build/realmite.jar" "$agent"
rm -rf -- "$build"
trap - EXIT
extra=("-javaagent:$agent=$profile")
if [[ $profile == divine ]]; then extra+=("-Doldmine.divine=$donor"); fi
cp="$cp:$agent"
cd "$game"
export XMODIFIERS=@im=none
exec java "${extra[@]}" -Xss16m -Djava.util.Arrays.useLegacyMergeSort=true -Xms128m -Xmx768m -Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=1 \
    "-Djava.library.path=$root/natives/linux" "-Duser.home=$instance" \
    "-Dminecraft.applet.TargetDirectory=$game" -cp "$cp" \
    net.minecraft.launchwrapper.Launch "$username" 0 --gameDir "$game" --assetsDir "$game/resources" \
    >"$instance/stdout.log" 2>"$instance/stderr.log"
