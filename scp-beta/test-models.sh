#!/bin/bash
set -eu
cd "$(dirname "$0")"
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
runtime="../keyboard/linux"
b="../1.8.1/data/.minecraft/bin"
cp="SCPBeta.jar:.:$b/minecraft.jar:$runtime/lwjgl.jar:$runtime/lwjgl_util.jar:$b/jinput.jar"
javac -cp "$cp" ModelCheck.java
java -Djava.library.path="$runtime:$b/natives" -cp "$cp" ModelCheck
