#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
java_bin=java
if [[ -n ${JAVA_HOME:-} ]]; then
    java_bin="$JAVA_HOME/bin/java"
elif [[ -x "$HOME/.local/opt/oldmine-java8/bin/java" ]]; then
    java_bin="$HOME/.local/opt/oldmine-java8/bin/java"
fi
for plugin in OldmineAuth OldmineCarry; do
    if [[ ! -s "plugins/$plugin.jar" ]]; then
        echo "Missing plugins/$plugin.jar. Run ./build-plugins.sh first." >&2
        exit 1
    fi
done
exec "$java_bin" -Xms512M -Xmx1024M -jar mcpc-plus-191.jar nogui "$@"
