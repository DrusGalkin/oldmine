#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
case "$(uname -m)" in
    x86_64|i?86) ;;
    *) echo "This client requires an x86 or x86-64 CPU." >&2; exit 1 ;;
esac
java_home=${OLDMINE_JAVA_HOME:-${JAVA_HOME:-}}
java=java
if [[ -n "$java_home" ]]; then
    java="$java_home/bin/java"
fi
if ! "$java" -version 2>&1 | grep -q 'version "1\.8\.'; then
    echo "Install Java 8 and set OLDMINE_JAVA_HOME to its installation directory." >&2
    exit 1
fi

nickname=${1:-Player}
exec "$java" -Xms512M -Xmx1024M -DLWJGL_DISABLE_XRANDR=true \
    "-Dminecraft.applet.TargetDirectory=$PWD" \
    "-Djava.library.path=$PWD/bin/natives" \
    -cp 'bin/oldmine-window.jar:bin/minecraft.jar:bin/lwjgl.jar:bin/lwjgl_util.jar:bin/jinput.jar' \
    oldmine.ClientWindow "$nickname" 0
