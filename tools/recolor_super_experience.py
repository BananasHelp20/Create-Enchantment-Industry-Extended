"""Recolor only experience-green pixels with a vibrant, detail-preserving fluid palette.

Usage: python tools/recolor_super_experience.py --create-jar CREATE.jar --cei-jar CEI.jar
Requires Pillow. Source JARs are read only; outputs belong to this expansion.
"""

import argparse
import bisect
from collections import Counter, defaultdict
from io import BytesIO
import json
from pathlib import Path
import zipfile

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/create_enchantment_industry_expansion"

# The fluid is much more saturated than the experience block. These cyan-blue
# counterparts keep that glow, from saturated shadows to pale liquid highlights.
# Intermediate colors are retained; this is NOT a reduced six-color output palette.
FLUID_PALETTE = (
    (0, 170, 213),
    (0, 194, 232),
    (0, 221, 246),
    (66, 245, 255),
    (170, 253, 255),
    (234, 255, 255),
)


def pixels(image):
    return list(image.get_flattened_data())


def green(pixel):
    r, g, b, a = pixel
    return a > 0 and g > r and g > b


def image_from(archive, path):
    return Image.open(BytesIO(archive.read(path))).convert("RGBA")


def linear_rgb(rgb):
    return tuple(channel / 255 / 12.92 if channel / 255 <= 0.04045
                 else ((channel / 255 + 0.055) / 1.055) ** 2.4 for channel in rgb)


def luminance(rgb):
    return sum(channel * weight for channel, weight in zip(linear_rgb(rgb), (0.2126, 0.7152, 0.0722)))


def brightness_inversions(mapping):
    ordered = sorted(mapping, key=lambda rgb: (luminance(rgb), rgb))
    return sum(luminance(before) < luminance(after)
               and luminance(mapping[before]) > luminance(mapping[after])
               for index, before in enumerate(ordered) for after in ordered[index + 1:])


def encoded_rgb(rgb):
    return tuple(round(255 * (channel * 12.92 if channel <= 0.0031308
                             else 1.055 * channel ** (1 / 2.4) - 0.055)) for channel in rgb)


def vibrant_fluid_mapping(colors):
    """Keep every source shade distinct and ordered, with the original contrast.

    Build a continuous cyan-blue gradient in linear light. Map source luminance
    proportionally to its luminance range, so fine shading and contrast survive.
    Reserve enough different 8-bit colors for the remaining source shades rather
    than merging near-equal colors through rounding. One global mapping keeps the
    same original shade identical across the bucket and every animation frame.
    """
    sources = sorted(colors, key=lambda rgb: (luminance(rgb), rgb))
    source_light = [luminance(rgb) for rgb in sources]
    candidates = set()
    for first, last in zip(FLUID_PALETTE, FLUID_PALETTE[1:]):
        start, end = linear_rgb(first), linear_rgb(last)
        candidates.update(encoded_rgb(tuple(a + (b - a) * step / 4096 for a, b in zip(start, end)))
                          for step in range(4097))
    # Include adjacent 8-bit colors so densely clustered source shades can keep
    # their spacing without jumping ahead along the gradient after rounding.
    neighbors = {(r, g, b) for rgb in candidates
                 for r in range(max(0, rgb[0] - 1), min(255, rgb[0] + 1) + 1)
                 for g in range(max(0, rgb[1] - 1), min(255, rgb[1] + 1) + 1)
                 for b in range(max(0, rgb[2] - 1), min(255, rgb[2] + 1) + 1)}
    minimum, maximum = luminance(FLUID_PALETTE[0]), luminance(FLUID_PALETTE[-1])
    pool = sorted((rgb for rgb in neighbors if minimum <= luminance(rgb) <= maximum),
                  key=lambda rgb: (luminance(rgb), rgb))
    lights = [luminance(rgb) for rgb in pool]
    assert len(pool) >= len(sources), "Gradient must have enough distinct shades"
    mapping = {sources[0]: pool[0], sources[-1]: pool[-1]}
    previous = 0
    errors = []
    for index in range(1, len(sources) - 1):
        fraction = (source_light[index] - source_light[0]) / (source_light[-1] - source_light[0])
        ideal = lights[0] + (lights[-1] - lights[0]) * fraction
        lower, upper = previous + 1, len(pool) - 1 - (len(sources) - 1 - index)
        assert lower <= upper
        proposed = bisect.bisect_left(lights, ideal)
        choices = {max(lower, min(upper, proposed)), max(lower, min(upper, proposed - 1))}
        chosen = min(choices, key=lambda candidate: (abs(lights[candidate] - ideal), candidate))
        mapping[sources[index]], previous = pool[chosen], chosen
        errors.append(abs(lights[chosen] - ideal) / (lights[-1] - lights[0]))
    assert len(set(mapping.values())) == len(colors), "No source shade may be merged or lost"
    assert all(luminance(mapping[a]) < luminance(mapping[b]) for a, b in zip(sources, sources[1:])), (
        "Every source shade must stay distinct and strictly ordered from dark to light")
    assert brightness_inversions(mapping) == 0
    maximum_error = max(errors, default=0)
    assert maximum_error < 0.02, "8-bit output must preserve normalized source contrast within two percent"
    return mapping, maximum_error


def write_preview(rows):
    scale, tile, margin = 8, 256, 24
    preview = Image.new("RGB", (margin + 3 * (tile + margin), 48 + len(rows) * (tile + 42)), "#20242a")
    draw = ImageDraw.Draw(preview)
    for column, title in enumerate(("Normal experience", "Previous mapping", "Vibrant fluid counterparts")):
        draw.text((margin + column * (tile + margin), 16), title, fill="white")
    for row, (name, original, previous, fixed) in enumerate(rows):
        top = 48 + row * (tile + 42)
        draw.text((margin, top), name, fill="white")
        for column, texture in enumerate((original, previous, fixed)):
            if texture is None:
                continue
            frame = texture.crop((0, 0, texture.width, texture.width))
            frame = frame.resize((frame.width * scale, frame.height * scale), Image.Resampling.NEAREST)
            x = margin + column * (tile + margin) + (tile - frame.width) // 2
            preview.paste(frame, (x, top + 24), frame)
    path = ROOT / "build/reports/super-experience-texture-comparison.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    preview.save(path)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--create-jar", type=Path, required=True)
    parser.add_argument("--cei-jar", type=Path, required=True)
    args = parser.parse_args()
    report = {"source_jars": [args.create_jar.name, args.cei_jar.name], "textures": []}
    with zipfile.ZipFile(args.create_jar) as create, zipfile.ZipFile(args.cei_jar) as cei:
        normal = image_from(create, "assets/create/textures/block/experience_block.png")
        special = image_from(cei, "assets/create_enchantment_industry/textures/block/super_experience_block.png")
        assert normal.size == special.size, "Reference animation dimensions must match"
        normal_animation = json.loads(create.read("assets/create/textures/block/experience_block.png.mcmeta"))
        special_animation = json.loads(cei.read("assets/create_enchantment_industry/textures/block/super_experience_block.png.mcmeta"))
        assert normal_animation == special_animation, "Reference animations must have matching frame order and timing"
        width = normal_animation["animation"].get("width", normal.width)
        height = normal_animation["animation"].get("height", width)
        assert normal.width == width and normal.height % height == 0
        pairs = defaultdict(set)
        frames = []
        for frame in range(normal.height // height):
            region = (0, frame * height, width, (frame + 1) * height)
            frame_pairs = Counter()
            for before, after in zip(pixels(normal.crop(region)), pixels(special.crop(region))):
                assert before[3] == after[3], "Reference alpha must match at each animation pixel"
                if green(before):
                    pairs[before[:3]].add(after[:3])
                    frame_pairs[(before[:3], after[:3])] += 1
            frames.append({"frame": frame, "compared_pixels": width * height,
                           "pairs": [{"normal": list(before), "super": list(after), "pixels": count}
                                     for (before, after), count in sorted(frame_pairs.items())]})
        report["reference_animation"] = {"frame_count": len(frames), "frame_size": [width, height],
                                         "animation": normal_animation, "frames": frames}
        assert pairs and all(len(targets) == 1 for targets in pairs.values()), "Reference palette must be unambiguous"
        palette = {color: next(iter(targets)) for color, targets in pairs.items()}
        report["block_palette"] = {str(before): list(after) for before, after in sorted(palette.items())}

        textures = [
            ("fluid/experience_still.png", "fluid/super_experience_still.png"),
            ("fluid/experience_flow.png", "fluid/super_experience_flow.png"),
            ("item/experience_bucket.png", "item/super_experience_bucket.png"),
        ]
        originals = {source: image_from(cei, "assets/create_enchantment_industry/textures/" + source)
                     for source, _ in textures}
        colors = {pixel[:3] for original in originals.values() for pixel in pixels(original) if green(pixel)}
        mapping, contrast_error = vibrant_fluid_mapping(colors)
        preview_rows = []
        report["source_shades_across_assets"] = len(colors)
        report["output_shades_across_assets"] = len(set(mapping.values()))
        report["fluid_palette_stops"] = [list(rgb) for rgb in FLUID_PALETTE]
        report["maximum_normalized_contrast_error"] = contrast_error
        report["block_palette_role"] = "Reference only; the liquid uses its own vibrant counterparts"
        report["brightness_inversions_across_assets"] = brightness_inversions({rgb: mapping[rgb] for rgb in colors})
        report["mapping_method"] = "Continuous vibrant cyan-blue gradient; one output shade per source shade; proportional luminance with zero brightness inversions"
        for source_name, target_name in textures:
            source_path = "assets/create_enchantment_industry/textures/" + source_name
            original = originals[source_name]
            dest = ASSETS / "textures" / target_name
            previous = Image.open(dest).convert("RGBA") if dest.exists() else None
            original_pixels = pixels(original)
            replacements = Counter()
            output_pixels = []
            for pixel in original_pixels:
                if not green(pixel):
                    output_pixels.append(pixel)
                    continue
                rgb = pixel[:3]
                output_pixels.append((*mapping[rgb], pixel[3]))
                replacements[(rgb, mapping[rgb])] += 1
            output = Image.new("RGBA", original.size)
            output.putdata(output_pixels)
            dest.parent.mkdir(parents=True, exist_ok=True)
            output.save(dest)
            decoded = Image.open(dest).convert("RGBA")
            assert decoded.size == original.size
            for before, after in zip(original_pixels, pixels(decoded)):
                assert before[3] == after[3], "Alpha must not change"
                if not green(before):
                    assert before == after, "Non-green pixels must be byte-for-byte identical"
                else:
                    assert after[:3] == mapping[before[:3]], "Every shade must use the same mapping in every frame and asset"
            input_shades = {before[:3] for before in original_pixels if green(before)}
            output_shades = {mapping[color] for color in input_shades}
            assert len(output_shades) == len(input_shades), "Every original liquid shade must remain distinct"
            current_mapping = {rgb: mapping[rgb] for rgb in input_shades}
            inversions = brightness_inversions(current_mapping)
            assert inversions == 0, "No bright source shade may become darker than a darker source shade"
            previous_inversions = None
            if previous is not None:
                previous_mapping = {before[:3]: after[:3] for before, after in zip(original_pixels, pixels(previous)) if green(before)}
                previous_inversions = brightness_inversions(previous_mapping)
            preview_rows.append((source_name, original, previous, output))
            meta = source_path + ".mcmeta"
            if meta in cei.namelist():
                dest.with_suffix(".png.mcmeta").write_bytes(cei.read(meta))
                assert dest.with_suffix(".png.mcmeta").read_bytes() == cei.read(meta)
            report["textures"].append({
                "file": target_name, "size": list(original.size),
                "recolored_pixels": sum(replacements.values()),
                "unchanged_pixels": sum(not green(pixel) for pixel in original_pixels),
                "input_shades": len(input_shades), "output_shades": len(output_shades),
                "brightness_inversions": inversions, "previous_brightness_inversions": previous_inversions,
                "mapping": [{"from": list(before), "to": list(after), "pixels": count} for (before, after), count in sorted(replacements.items())],
            })

        write_preview(preview_rows)

        # Retain the source project's license alongside the derived texture assets.
        license_name = next((name for name in cei.namelist() if name.lower() in {"license.txt", "license", "copying"}), None)
        if license_name:
            dest = ROOT / "src/main/resources/META-INF/licenses/create-enchantment-industry-textures.txt"
            dest.parent.mkdir(parents=True, exist_ok=True)
            dest.write_bytes(cei.read(license_name))

    report_path = ROOT / "build/reports/super-experience-textures.json"
    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    for texture in report["textures"]:
        print(f"{texture['file']}: {texture['recolored_pixels']} green pixels replaced; {texture['unchanged_pixels']} other pixels unchanged; {texture['input_shades']} -> {texture['output_shades']} shades; {texture['brightness_inversions']} brightness inversions")
    print(f"Validated every pixel of all three textures, both animation metadata files, and all {len(colors)} distinct liquid shades. Block-pair reference: {len(frames)} animation frames.")


if __name__ == "__main__":
    main()
