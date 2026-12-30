"""Generate the Super Printer's netherite-and-charcoal palette and a pixel-exact preview.

Usage: python tools/generate_super_printer_palette.py --create-jar CREATE.jar
Requires Pillow. Minecraft applies these palette rows to Create's original sprite
at resource load; the mod does not bundle a copy of that original artwork.
"""

import argparse
from io import BytesIO
import json
from pathlib import Path
from zipfile import ZipFile
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
BRASS = [(175, 121, 79), (191, 142, 85), (206, 160, 90), (228, 183, 99),
         (247, 203, 108), (251, 220, 125), (255, 235, 140)]
# Seven distinct, brightness-ordered colors sampled from vanilla netherite.
NETHERITE = [(36, 30, 31), (49, 41, 42), (59, 57, 59), (67, 64, 67),
            (72, 69, 72), (77, 73, 77), (90, 87, 90)]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--create-jar", type=Path, required=True)
    args = parser.parse_args()
    with ZipFile(args.create_jar) as archive:
        original = Image.open(BytesIO(archive.read("assets/create/textures/block/smart_pipe_2.png"))).convert("RGBA")
    source = list(original.get_flattened_data())
    brown = sorted({pixel[:3] for pixel in source if pixel[3] and pixel[0] > pixel[1] >= pixel[2]
                    and pixel[:3] not in BRASS}, key=lambda rgb: (sum(a * b for a, b in zip(rgb, (0.2126, 0.7152, 0.0722))), rgb))
    dark_gray = [(round(24 + 24 * index / max(1, len(brown) - 1)),) * 3 for index in range(len(brown))]
    mapping = dict(zip(BRASS, NETHERITE))
    mapping.update(zip(brown, dark_gray))
    assert len(mapping) == len(set(mapping.values())), "Every brass and brown shade must stay distinct"
    result = [(*mapping.get(pixel[:3], pixel[:3]), pixel[3]) if pixel[3] else pixel for pixel in source]
    for before, after in zip(source, result):
        assert before[3] == after[3], "Transparency must not change"
        if before[:3] not in mapping:
            assert before == after, "Pixels outside the metal palette must remain byte-for-byte identical"
    assert len(set(source)) == len(set(result)), "No source texture detail may collapse"
    destination = ROOT / "src/main/resources/assets/create_enchantment_industry_expansion/textures/palette"
    destination.mkdir(parents=True, exist_ok=True)
    for name, colors in [("printer_original", list(mapping)), ("printer_netherite", list(mapping.values()))]:
        palette = Image.new("RGBA", (len(colors), 1))
        palette.putdata([(*color, 255) for color in colors])
        palette.save(destination / (name + ".png"))
    fixed = Image.new("RGBA", original.size)
    fixed.putdata(result)
    reports = ROOT / "build/reports"
    reports.mkdir(parents=True, exist_ok=True)
    fixed.save(reports / "super-printer-front-preview.png")
    preview = Image.new("RGB", (560, 310), "#20242a")
    draw = ImageDraw.Draw(preview)
    for index, (title, texture) in enumerate([("Original brass plate", original), ("Netherite and dark-gray housing", fixed)]):
        left = 16 + index * 280
        draw.text((left, 12), title, fill="white")
        enlarged = texture.resize((256, 256), Image.Resampling.NEAREST)
        preview.paste(enlarged, (left, 36), enlarged)
    preview.save(reports / "super-printer-plate-comparison.png")
    report = {"size": list(original.size), "brass_pixels_recolored": sum(pixel[:3] in BRASS and pixel[3] > 0 for pixel in source),
              "brown_pixels_recolored": sum(pixel[:3] in brown and pixel[3] > 0 for pixel in source),
              "unchanged_pixels": sum(a == b for a, b in zip(source, result)),
              "original_shades": len(set(source)), "output_shades": len(set(result)),
              "mapping": [{"original": list(a), "replacement": list(b)} for a, b in mapping.items()]}
    (reports / "super-printer-plate.json").write_text(json.dumps(report, indent=2) + "\n")
    print(f"Recolored {report['brass_pixels_recolored']} brass and {report['brown_pixels_recolored']} brown pixels; {report['unchanged_pixels']} pixels unchanged; all shades preserved.")


if __name__ == "__main__":
    main()
