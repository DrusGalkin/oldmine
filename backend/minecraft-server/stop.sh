#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

# Match both the server directory and the JAR so other Java processes stay running.
for proc in /proc/[0-9]*; do
    [[ "$proc/cwd" -ef . ]] || continue
    [[ "$(readlink "$proc/exe" 2>/dev/null)" == */java ]] || continue
    grep -Fzxq 'mcpc-plus-191.jar' "$proc/cmdline" || continue
    pid=${proc##*/}
    echo "Stopping Minecraft (PID $pid). Waiting for world saves..."
    # MCPC+ registers CraftBukkit's shutdown hook for SIGTERM.
    kill -TERM "$pid"
    for ((attempt=0; attempt<240; attempt++)); do
        if [[ ! "$proc/cwd" -ef . ]]; then
            echo "Minecraft stopped."
            exit 0
        fi
        sleep 0.5
    done
    echo "Server is still stopping. Check server.log." >&2
    exit 1
done
echo "Minecraft is already stopped."
