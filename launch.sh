#!/bin/bash
set -eu
cd -- "$(dirname -- "$0")/1.8.1/data"
bin="$PWD/.minecraft/bin"
runtime="$PWD/../../keyboard/linux"
export XMODIFIERS="@im=none"
exec bash "$PWD/../../keyboard/touchpad.sh" "$HOME/.local/opt/oldmine-java8/bin/java" -Xmx1G -Duser.home="$PWD" -Djava.library.path="$runtime:$bin/natives" -cp "$runtime/lwjgl.jar:$PWD/../../ru/Russian.jar:$PWD/../../scp-beta/EffectsBeta.jar:$bin/minecraft.jar:$runtime/lwjgl_util.jar:$bin/jinput.jar" net.minecraft.client.Minecraft "${1:-Player}"
