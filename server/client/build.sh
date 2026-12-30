#!/bin/bash
set -eu
cd -- "$(dirname -- "$0")/../.."
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
b="$PWD/1.8.1/data/.minecraft"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
# Beta packet 24 identifies mobs by class, while SCPBeta saves all 36 as one class.
{
    echo 'public class NetTypes {'
    for i in {0..35}; do
        echo "public static class Mob$i extends SCPMobs.Creature { public Mob$i(rv w){super(w,SCPMobs.Kind.values()[$i]);} }"
    done
    echo '}'
} >"$out/NetTypes.java"
sed "s/\bCoffee\b/NetCoffee/g;s/final class NetCoffee/class NetCoffee/" scp-beta/Coffee.java >"$out/NetCoffee.java"
javac -encoding UTF-8 -cp "scp-beta/EffectsBeta.jar:$b/bin/minecraft.jar:$b/mods/industrialcraft-2-client_1.23.jar:$b/mods/SCPBeta.jar:flan-beta/FlanBeta.jar:keyboard/linux/lwjgl.jar" -d "$out" server/client/mod_SCPNet.java server/client/FlanClient.java "$out/NetCoffee.java" "$out/NetTypes.java"
(cd "$out"; jar cf SCPNet.jar *.class)
cp "$out/SCPNet.jar" "${SCPNET_OUTPUT:-$b/mods/SCPNet.jar}"
