"""Author the expansion's small Ponder structures and English scene text.

Run with Python 3 from any directory. No third-party packages are needed.
"""

import gzip
import json
from pathlib import Path
import re
import struct

ROOT = Path(__file__).resolve().parents[1]
MOD = "create_enchantment_industry_expansion"
ASSETS = ROOT / "src/main/resources/assets" / MOD


def string(value):
    raw = value.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def tag(kind, name, payload):
    return bytes([kind]) + string(name) + payload


def int_tag(name, value):
    return tag(3, name, struct.pack(">i", value))


def list_tag(name, kind, entries):
    return tag(9, name, bytes([kind]) + struct.pack(">i", len(entries)) + b"".join(entries))


def ints(name, values):
    return list_tag(name, 3, [struct.pack(">i", x) for x in values])


def write_structure(name, size, blocks):
    palette = []
    encoded_blocks = []
    for position, block, properties in blocks:
        state = (block, tuple(sorted(properties.items())))
        if state not in palette:
            palette.append(state)
        encoded_blocks.append(ints("pos", position) + int_tag("state", palette.index(state)) + b"\x00")
    encoded_palette = []
    for block, properties in palette:
        entry = tag(8, "Name", string(block))
        if properties:
            entry += tag(10, "Properties", b"".join(tag(8, k, string(v)) for k, v in properties) + b"\x00")
        encoded_palette.append(entry + b"\x00")
    root = int_tag("DataVersion", 3955) + ints("size", size)
    root += list_tag("palette", 10, encoded_palette)
    root += list_tag("blocks", 10, encoded_blocks) + list_tag("entities", 10, [])
    path = ASSETS / "ponder" / (name + ".nbt")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(gzip.compress(b"\x0a\x00\x00" + root + b"\x00", mtime=0))


def base(size):
    # Match the checkerboard used in Create's own Ponder structures.
    return [((x, 0, z), "minecraft:white_concrete" if (x + z) % 2 == 0 else "minecraft:snow_block", {})
            for x in range(size) for z in range(size)]


charging = base(5) + [
    ((2, 1, 2), "minecraft:glass", {}),
    ((2, 2, 2), "minecraft:lightning_rod", {"facing": "up", "powered": "false", "waterlogged": "false"}),
]
processing = base(7) + [
    ((0, 1, 2), "create:andesite_casing", {}),
    ((1, 1, 2), "create:andesite_casing", {}),
    ((2, 1, 2), "create:andesite_casing", {}),
    ((0, 2, 2), "create:creative_motor", {"facing": "east"}),
    ((1, 2, 2), "create:encased_fan", {"facing": "east", "waterlogged": "false"}),
    ((2, 2, 2), MOD + ":thunder_block", {}),
    ((4, 1, 2), "create:depot", {"waterlogged": "false"}),
]
write_structure("thunder_charging", (5, 5, 5), charging)
write_structure("thundering", (7, 5, 7), processing)
write_structure("super_experience", (7, 5, 7), processing)

source = (ROOT / "src/main/java/com/williamriegler/ceie/client/ponder/ExpansionPonderScenes.java").read_text(encoding="utf-8")
lang_path = ASSETS / "lang/en_us.json"
lang = json.loads(lang_path.read_text(encoding="utf-8"))
lang = {key: value for key, value in lang.items() if not key.startswith(MOD + ".ponder.") and "super_experience_hatch" not in key}
sections = re.split(r"public static void \w+\(SceneBuilder builder, SceneBuildingUtil util\)", source)[1:]
for section in sections:
    title = re.search(r'scene.title\("([^"]+)", "([^"]+)"\)', section)
    if not title:
        continue
    key = MOD + ".ponder." + title[1]
    lang[key + ".header"] = title[2]
    for index, text in enumerate(re.findall(r'\.text\("([^"]+)"\)', section), 1):
        lang[key + ".text_" + str(index)] = text
lang_path.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
print("Generated 3 Ponder structures and English text for 3 scenes.")
