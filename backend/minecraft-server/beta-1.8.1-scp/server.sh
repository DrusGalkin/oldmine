#!/bin/bash
set -eu
cd -- "$(dirname -- "$0")"
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
b="$PWD/1.8.1/data/.minecraft"
cp="$PWD/scp-beta/EffectsBeta.jar:$b/bin/minecraft.jar:$b/mods/industrialcraft-2-client_1.23.jar:$b/mods/SCPBeta.jar:$b/mods/FlanBeta.jar:$PWD/keyboard/linux/lwjgl.jar:$PWD/keyboard/linux/lwjgl_util.jar:$b/bin/jinput.jar"
if ! command -v javac >/dev/null; then echo "Нужен JDK 8. Укажите его каталог bin в PATH." >&2; exit 1; fi
if [[ ! -f "$b/mods/SCPBeta.jar" ]]; then echo "Не найден SCPBeta.jar" >&2; exit 1; fi
if [[ ! -f scp-beta/EffectsBeta.jar ]]; then echo "Не найден scp-beta/EffectsBeta.jar из сборки 0.18" >&2; exit 1; fi
mkdir -p server/out
javac -XDignore.symbol.file -encoding UTF-8 -cp "$cp" -d server/out server/*.java
java -cp "server/out:$cp" HeadlessIC2 server/out
exec java -Xmx1G -Djava.awt.headless=true -cp "server/out:$cp" Server "$@"
