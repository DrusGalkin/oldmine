"""Render a legacy Anvil overworld with NBT 1.5.1 and Pillow."""
import argparse
import time
import subprocess
import sys
import json
from pathlib import Path

from nbt import nbt, world
from PIL import Image, ImageColor

parser = argparse.ArgumentParser()
parser.add_argument("server_id", type=int)
parser.add_argument("world", type=Path)
parser.add_argument("--output", type=Path, default=Path(__file__).resolve().parents[1] / "public" / "maps")
parser.add_argument("--watch", action="store_true")
args = parser.parse_args()

if args.watch:
    previous = None
    while True:
        try:
            files = [args.world / "level.dat", *sorted((args.world / "region").glob("*.mca"))]
            current = [(file, file.stat().st_mtime_ns) for file in files]
            if current != previous:
                subprocess.run([sys.executable, __file__, str(args.server_id),
                                str(args.world), "--output", str(args.output)], check=True)
                previous = current
        except (OSError, subprocess.CalledProcessError) as error:
            print(error, file=sys.stderr)
        time.sleep(3)

data = nbt.NBTFile(str(args.world / "level.dat"))["Data"]
spawn = [data[k].value for k in ("SpawnX", "SpawnZ")]
colors = {
    1: "93918c", 2: "88ac53", 3: "98704a", 4: "777874", 5: "c49a63",
    8: "397eaf", 9: "397eaf", 10: "ff7222", 11: "ff7222", 12: "e6d49a",
    13: "9b9693", 17: "785333", 18: "427134", 31: "85a950", 35: "dedbd1",
    45: "a86651", 48: "677359", 60: "714323", 78: "eef5f6", 79: "93c7e6",
    80: "ffffff", 81: "518335", 82: "aeb5bc", 83: "90bd51", 86: "db852c",
    98: "898986", 110: "907c86", 111: "477e3a", 161: "386135",
}
palette = {k: ImageColor.getrgb("#" + v) for k, v in colors.items()}
surface = {}
for chunk in world.WorldFolder(str(args.world)).iter_nbt():
    level = chunk["Level"]
    x, z = (level[k].value * 16 for k in ("xPos", "zPos"))
    sections = {s["Y"].value: s["Blocks"].value for s in level["Sections"]}
    for i, height in enumerate(level["HeightMap"].value):
        for y in range(min(height, 256) - 1, -1, -1):
            section = sections.get(y // 16)
            block = section[(y % 16) * 256 + i] if section else 0
            if block:
                surface[x + i % 16, z + i // 16] = (y, block)
                break

xs, zs = zip(*surface)
left, top = min(xs), min(zs)
width, height = max(xs) - left + 1, max(zs) - top + 1
image = Image.new("RGBA", (width, height))
for (x, z), (y, block) in surface.items():
    north = surface.get((x, z - 1), (y,))[0]
    shade = max(-42, min(32, (y - north) * 13))
    rgb = palette.get(block, (141, 130, 113))
    image.putpixel((x - left, z - top), tuple(max(0, min(255, c + shade)) for c in rgb))

folder = args.output / str(args.server_id)
folder.mkdir(parents=True, exist_ok=True)
version = time.time_ns() // 1_000_000
metadata = dict(left=left, top=top, width=width, height=height, spawn=spawn, version=version)
# Publish the revision only after the new image is fully written.
temporary = folder / f".{version}.png"
image.save(temporary)
temporary.replace(folder / "surface.png")
temporary = folder / f".{version}.json"
temporary.write_text(json.dumps(metadata) + "\n")
temporary.replace(folder / "map.json")
