#!/bin/bash
set -eu
cd "$(dirname "$0")"
export PATH="$HOME/.local/opt/oldmine-java8/bin:$PATH"
python3 readrar.py 'SCP CRAFT by Mikael Mosh/SCP CRAFT/data/.minecraft/bin/minecraft.jar' >/dev/null
mapfile -t classes < <(unzip -Z1 minecraft.jar | grep '^SCPCraft/models/SCPModel.*class$' | sed 's/\.class$//')
javap -p -classpath minecraft.jar -c "${classes[@]}" > models
python3 convert.py
mapfile -t documents < <(unzip -Z1 minecraft.jar | grep '^SCPCraft/items/SCPItem[0-9].*class$' | sed 's/\.class$//')
javap -p -classpath minecraft.jar -c "${documents[@]}" > documents
javap -p -classpath minecraft.jar -c amq > amq
python3 rooms.py >report
python3 pack.py minecraft.jar
python3 effects.py minecraft.jar
