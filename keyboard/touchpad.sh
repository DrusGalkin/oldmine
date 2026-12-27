#!/bin/bash
# Keep the touchpad available while movement keys are held.
schema=org.gnome.desktop.peripherals.touchpad
key=disable-while-typing
if command -v gsettings >/dev/null && [[ $(gsettings get "$schema" "$key") == true ]]; then
    if gsettings set "$schema" "$key" false; then
        trap 'gsettings set "$schema" "$key" true' EXIT
    fi
fi
"$@"
