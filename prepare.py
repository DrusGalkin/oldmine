"""Prepare the pinned Alpha client and native libraries, without external assets."""
import hashlib
import json
import re
import sys
import tempfile
import urllib.request
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent / "local"
CACHE = ROOT / "cache"
MANIFEST = "6054271bd0a275ed3030be97b6e9f81977abdf5d"


def fetch(url, digest, name):
    target = CACHE / name
    if target.is_file() and hashlib.sha1(target.read_bytes()).hexdigest() == digest:
        return target
    print("Downloading", name, flush=True)
    with urllib.request.urlopen(url, timeout=60) as response:
        data = response.read()
    if hashlib.sha1(data).hexdigest() != digest:
        raise ValueError(f"Incorrect SHA1 for {name}")
    with tempfile.NamedTemporaryFile(dir=CACHE, delete=False) as temp:
        temp.write(data)
    Path(temp.name).replace(target)
    return target


def artifact(info):
    return fetch(info["url"], info["sha1"], Path(info["path"]).name)


def prepare(platform):
    CACHE.mkdir(parents=True, exist_ok=True)
    natives = ROOT / "natives" / platform
    natives.mkdir(parents=True, exist_ok=True)
    manifest = fetch(f"https://piston-meta.mojang.com/v1/packages/{MANIFEST}/a1.1.0.json",
                     MANIFEST, "a1.1.0.json")
    version = json.loads(manifest.read_bytes())
    client = version["downloads"]["client"]
    jars = [fetch(client["url"], client["sha1"], "a1.1.0.jar")]
    for lib in version["libraries"]:
        # This manifest has alternative builds for OS X 10.5 only.
        if any(rule["action"] == "allow" and rule.get("os", {}).get("name") == "osx"
               for rule in lib.get("rules", [])):
            continue
        downloads = lib["downloads"]
        if "artifact" in downloads:
            jars.append(artifact(downloads["artifact"]))
        native = downloads.get("classifiers", {}).get("natives-" + platform)
        if native:
            with zipfile.ZipFile(artifact(native)) as archive:
                for name in archive.namelist():
                    if re.fullmatch(r"[\w-]+\.(so|dll)", name):
                        data = archive.read(name)
                        target = natives / name
                        if not target.exists() or target.read_bytes() != data:
                            target.write_bytes(data)
    (ROOT / "classpath.txt").write_text("".join(j.name + "\n" for j in jars), encoding="ascii")
    print("Verified", version["id"], platform, len(jars), "JARs")


if __name__ == "__main__":
    prepare("windows" if sys.platform == "win32" else "linux")
