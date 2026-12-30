# Create Enchantment Industry Expansion

A Minecraft **1.21.1** addon for **NeoForge**, requiring **Create: Enchantment Industry**.

## Block of Thunder

1. Place an ordinary glass block (`minecraft:glass`).
2. Place an upright lightning rod directly on top of it.
3. Let **five separate lightning bolts** strike that rod.

After the fifth strike, the glass becomes a **Block of Thunder**, with animated,
branching lightning enclosed inside the glass. The rod stays in place. The first
four charges survive chunk unloads and world reloads. Breaking and replacing the
glass resets the charge; Silk Touch returns ordinary, uncharged glass.
Sideways rods, stained glass and glass panes do not count. The thunder block drops
itself when broken and can be moved to a processing setup. It has no crafting recipe.

## Bulk thundering

Point a powered encased fan through a Block of Thunder, with dropped items, a belt
or a depot on the other side:

```text
Encased Fan --> Block of Thunder --> Experience items
```

- Create's experience nuggets become Enchantment Industry's super experience nuggets.
- Create's experience blocks become Enchantment Industry's super experience blocks.
- Bucket o' Enchanting becomes Bucket o' Super Enchanting, retaining the filled
  bucket without producing an extra empty bucket.
- Conversion is **one for one**, including whole stacks.
- The thunder block is a reusable catalyst and allows the air current through.
- Processing uses Create's standard fan processing time and stack size scaling.
- Other items stay unchanged; the contained lightning does not harm entities.

The three recipes use the `create_enchantment_industry_expansion:thundering` recipe
type and can be changed or extended with data packs.

## Liquid super experience

Grinding a super experience nugget produces **3 mB** of liquid super experience;
grinding a super experience block produces **27 mB**. Compact **27 mB** in a basin
with a mechanical press to recover a super experience block.

The expansion replaces Enchantment Industry's two existing super experience
grinding recipes so they produce this fluid instead of normal experience. Normal
experience recipes keep their original outputs.

Liquid super experience has a bucket, source and flowing forms. Its fluid frames,
**Bucket o' Super Enchanting**, textures preserve the original artwork,
with only green pixels replaced using vibrant cyan-blue counterparts suited to
the liquid's stronger saturation.
All non-green pixels, transparency, dimensions, and animation timing are preserved.
Its density, viscosity, flow rate, light level, blast resistance and entity physics
match normal liquid experience. It also uses Enchantment Industry's placement
configuration: when `experienceVaporizeOnPlacement` is enabled (the upstream
default), placing a bucket releases experience instead of leaving a fluid source.
Pipes, tanks, buckets, dispensers and open pipe experience effects are supported.
Like normal experience, it is excluded from Create's bottomless fluid sources.

## Storage and blaze machines

Use Dragons Plus's existing **Fluid Hatch** on a Create fluid tank to empty or
refill super experience buckets. No separate Super Experience Hatch is added.
The ordinary Experience Hatch can withdraw super experience when filtered to the
super bucket, but cannot turn ordinary player XP into super fluid. Withdrawal
uses the installed super nugget's XP value per 3 mB grinding yield. In Enchantment
Industry 2.5.5 both nugget items award 3 XP on use.

Blaze Enchanters, Blaze Forgers, and the optional Classic Blaze Enchanter hold
**40,000 mB in each normal and super experience reserve**. Pipes route normal and
super fluid into their matching reserves, and extraction preserves the fluid
kind. Existing item fuel, processing, and saved machine contents still work.
Super buckets count as special fuel and return an empty bucket. Filling with a
super bucket or a pump activates super mode, like a Cake o' Enchanting. Pipes
can connect to the sides as well as underneath, and heat changes update immediately.

## Super Printer

Craft one **Super Printer** in a crafting table using a horizontal row:

```text
Netherite Ingot | Printer | Netherite Ingot
```

Place it two blocks above a belt or depot, just like the normal Printer. Set an
enchanted source in its filter slot: swords, armor, enchanted books, Enchanting
Templates, Super Enchanting Templates, and other enchanted items are supported.
The source remains in the filter and is never consumed.

The printer copies those enchantments onto compatible equipment, books, or either
kind of Enchanting Template. A plain book becomes an enchanted book; templates
store the enchantments for later use. Already-enchanted items, books, and templates
are valid sources, but cannot be printed on. Both printer variants skip already-
enchanted targets in every printing mode without consuming ink or experience.
Custom names, durability, and other data on unenchanted targets are preserved.
Incompatible jobs consume no fluid. Books and
templates can store enchantments without equipment-type restrictions.

Enchantment printing uses **liquid super experience** and Enchantment Industry's
configured enchanted-book printing costs and denylist. The Super Printer holds
**50,000 mB** and rejects normal experience; normal Printers reject super experience.
Other printer functions and their inks, such as name-tag and written-book printing,
remain available. The upgraded block uses the normal animated printer mechanism,
with a netherite base and the normal printer's detailed front plate recolored
from brass to netherite, with the brown housing changed to darker gray. All
original shading, pattern details, and transparency are preserved. It appears in Enchantment
Industry's existing creative tab.

## Ponder guides

Hover an item and hold **W** to Ponder:

- **Block of Thunder:** capturing five lightning strikes and bulk thundering.
- **Bucket o' Super Enchanting:** bucket conversion through thundering.

The Block of Thunder, super bucket, and Super Printer appear in Enchantment Industry's existing
creative inventory tab. The expansion does not add a separate tab.

## Requirements

- Java **21** JDK (Java 8 cannot run this build).
- NeoForge **21.1.269** or newer within the 21.1 series.
- Create **6.0.10** or newer within the 6.x series.
- Create: Enchantment Industry **2.5.5** or newer within the 2.x series.
- Create: Dragons Plus and the other dependencies required by those mods.

Development dependencies are downloaded by Gradle, including Create, Dragons Plus,
Ponder and Flywheel. JEI is included only in development runs for recipe browsing;
it is not a required dependency and is not bundled. Install the required mods separately when using the built jar
in a normal Minecraft instance. They are not bundled into this addon.

## Build and run

In PowerShell, select an installed Java 21 JDK if your default Java is older:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot'
./gradlew.bat build
./gradlew.bat runClient
```

On Linux/macOS, use `./gradlew build` and `./gradlew runClient` with Java 21.
The first build downloads Minecraft development files and may take several minutes.
The installable mod is `build/libs/create-enchantment-industry-expansion-1.21.1-0.2.0.jar`.
The `-sources.jar` is for development only.

`./gradlew.bat runServer` starts a dedicated development server in `run/`.
Read and accept Minecraft's EULA in `run/eula.txt` before using the server.

## Verification

```powershell
./gradlew.bat build
./gradlew.bat runGameTestServer
```

The twenty-three integration tests cover the shared creative tab without duplicate
entries, five distinct lightning strikes, charge persistence, valid placement,
fan and depot processing, nugget and bucket conversion, fluid properties and
recipes, safe hatch bucket transfers, player XP withdrawal, and the 40,000 mB
blaze machine reserves with both fluid types, overflow, saving, and item fuels.
They also exercise actual bucket clicks and Create pump/pipe transfers into both
machines, asserting that only the super reserve fills and super mode activates.
Super Printer tests cover crafting, capacity and fluid separation, 25 enchanted
source/target combinations, target restrictions and item-data preservation, real depot
printing and exact fluid costs, inherited name printing, source reloads, and safe
schematic serialization. Already-enchanted book targets are checked for rejection
and zero fluid consumption on a real depot.
Test classes and the test structure are excluded from release jars.

`./gradlew.bat runClient -PvalidatePonder` also compiles and executes all three
expansion Ponder storyboards when a world is joined, logging the result.
`python tools/generate_ponder_assets.py` regenerates the three structure files and
English scene text from the scene definitions.
All scenes use Create's white-concrete/snow-block checkerboard. Their layouts are
validated for grid alignment, elevated fan processing and the converted bucket output.
The same check verifies both fluid sprites are present in the block texture atlas.

`python tools/recolor_super_experience.py --create-jar CREATE.jar --cei-jar CEI.jar`
regenerates the three textures from the upstream mod JARs using Pillow. The fluid
has a custom vibrant cyan-blue palette with saturated shadows, luminous midtones,
and pale blue-white highlights. A continuous gradient preserves every distinct
source shade: 117 for still fluid, 47 for flowing fluid, and 34 for the bucket,
with 135 distinct colors across the three assets. No shades are merged.
One mapping is shared across every texture and animation frame. The script checks
all source-shade pairs for brightness reversals and requires zero inversions. It
also checks proportional brightness spacing to retain the original contrast.
The 16-frame block-pair comparison remains recorded as a reference, rather than
restricting the liquid to the block's less vibrant palette.
Every non-green pixel and alpha value is checked for equality. The script writes
a side-by-side preview to `build/reports/super-experience-texture-comparison.png`.
The upstream texture license and attribution are included in `META-INF/licenses/`.

Recipes, loot tables, language entries and model assets are maintained directly
under `src/main/resources/`.

## Development

Import this directory as a Gradle project in IntelliJ IDEA or Eclipse using JDK 21.
The mod ID is `create_enchantment_industry_expansion`. The entry point is
`src/main/java/com/williamriegler/ceie/CreateEnchantmentIndustryExpansion.java`.
Versions and mod identity are configured in `gradle.properties`; dependency
requirements are expanded into `META-INF/neoforge.mods.toml` during the build.

Upstream references:
- [NeoForge 1.21.1 MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle)
- [Create: Enchantment Industry source](https://github.com/DragonsPlusMinecraft/CreateEnchantmentIndustry)
- [Enchantment Industry published artifacts](https://maven.dragons.plus/releases/plus/dragons/createenchantmentindustry/create-enchantment-industry-1.21.1/maven-metadata.xml)

`python tools/generate_super_printer_palette.py --create-jar CREATE.jar` regenerates
the two palette rows for the front plate. Minecraft applies the palette swap to
Create's original texture during resource loading, preserving the original pixels
and transparency. A side-by-side preview is written under `build/reports/`.
