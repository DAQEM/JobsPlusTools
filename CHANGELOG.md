# Changelog

All notable changes to Jobs+ Tools are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [2.0.0-PR1] - 2026-12-16

Minecraft 1.20.1. Snapshot build, published to `https://maven.daqem.com/snapshots` only.

### Changed
- Backported Jobs+ Tools `9.1.0-PR3` from Minecraft 1.21.1 to Minecraft 1.20.1 across Fabric and Forge (Java 17, Fabric API `0.92.13+1.20.1`, Fabric Loader `0.20.1`, Forge `47.4.29`, Parchment `2023.09.03`, Fabric Loom `1.10.5`, ModDevGradle `2.0.150`, Gradle `8.14.9`). All tools, tiers, modes, recipes, advancements, and item restrictions of 9.1.0-PR3 are kept, including the copper tools and lava fishing.
- Forge replaces NeoForge: `jobsplustools-forge` takes the place of `jobsplustools-neoforge`, and the `com.daqem.jobsplustools.neoforge` package is now `com.daqem.jobsplustools.forge`.
- Updated upstream DAQEM library dependencies to Knot `2.0.0-PR2`, and UILib, YAMLConfig, Arc, Item Restrictions, and Jobs+ `2.0.0-PR1`. Only Knot is required. Arc, Item Restrictions, and Jobs+ are still optional.
- The item restrictions have `"required_mod": "jobsplus"`, so that Item Restrictions skips them without errors when Jobs+ is not installed.
- **Commands and datapacks:** Minecraft 1.20.1 has no item components, so the mode, experience, and potions of an item are in its tag, under the same `jobsplustools:mode`, `jobsplustools:experience`, and `jobsplustools:potion_storage` ids. An item without the tag has the default value of its tier. The `contents` of `jobsplustools:potion_storage` have the format of a potion's tag, such as `{Potion: "minecraft:healing"}`.
- Minecraft 1.20.1 decides by the class of an item which enchantments it can have, instead of by the `minecraft:enchantable` item tags. Trowels, wands, and wrenches can therefore also have Efficiency, Silk Touch, and Fortune, like all other digger items.
- Our bows and fishing rods are in the common tags of each loader: `#c:bows` on Fabric, and `#forge:tools/bows` and `#forge:tools/fishing_rods` on Forge. They are still in `#c:tools/bow` and `#c:tools/fishing_rod` on both.
- **Breaking for addons:** `JobsPlusToolsDataComponentTypes` is replaced by `JobsPlusToolsItemComponents`. Its `ItemComponentType`s have `get`, `set`, `has`, and `update` methods that take the item stack.
- **Breaking for addons:** The `HammerItem`, `HarvesterItem`, and `LongswordItem` constructors take the attack damage as an `int`, like the vanilla classes they extend.

## [9.1.0-PR3] - 2026-12-16

Minecraft 1.21.1. Snapshot build, published to `https://maven.daqem.com/snapshots` only.

### Changed
- Changed Arc, Item Restrictions, and Jobs+ from required to optional dependencies (`suggests` on Fabric, `optional` on NeoForge) so Jobs+ Tools can be used standalone with only Knot installed.

## [9.1.0-PR2] - 2026-12-15

Minecraft 1.21.1. Snapshot build, published to `https://maven.daqem.com/snapshots` only.

### Added
- Netherite fishing rods can fish in lava. Their bobbers don't burn, float in lava, and catch the same loot as in water, including treasure in open lava. The catch is immune to fire and lava for 5 seconds, so it doesn't burn while it is reeled in. All other fishing rods still only fish in water.
- Added Arc, Item Restrictions, and Jobs+ as required dependencies, as the item restrictions of the tools need them. They were already needed, but the mod didn't declare them.

### Changed
- Updated upstream DAQEM library dependencies to Knot `9.2.0-PR2`, YAMLConfig `9.1.0-PR3`, Arc `9.2.0-PR3`, Item Restrictions `9.1.0-PR2`, and Jobs+ `9.2.0-PR2`.
- The bobbers of our fishing rods are now `jobsplustools:fishing_hook` entities instead of `minecraft:fishing_bobber`, so that the client knows whether they float in lava.
- The NeoForge development runs now load UILib, YAMLConfig, Arc, Item Restrictions, and Jobs+.

### Fixed
- Fixed wands accepting potions without effects, such as water bottles and awkward, mundane, and thick potions.
- Fixed wands that already hold a potion without effects showing a black tip. They now have the color of a water bottle.
- Fixed `jobsplustools:fishing_hook` having no renderer.
- Fixed the fishing rod showing its uncast model while some bobbers of a multi-bobber cast are still out.
- Fixed `fabric.mod.json` referencing an icon that doesn't exist.

## [9.1.0-PR1] - 2026-12-15

Minecraft 1.21.1. Snapshot build, published to `https://maven.daqem.com/snapshots` only.

### Added
- Added a `publish-snapshot.yml` workflow, which publishes `-PR` versions from the `1.21.1-snapshot` branch to the DAQEM snapshot Maven.

### Changed
- Backported Jobs+ Tools `23.1.0` from Minecraft 26.4 to Minecraft 1.21.1 across Fabric and NeoForge (Java 21, Fabric API `0.116.19+1.21.1`, Fabric Loader `0.20.1`, NeoForge `21.1.268`, Parchment `2024.11.17`, Fabric Loom Remap `1.17.21`, Gradle `9.9.4`). All tools, tiers, modes, recipes, advancements, and item restrictions of 26.4 are kept, including the copper tools.
- Updated upstream DAQEM library dependencies to Knot `9.2.0-PR1`, UILib `9.1.0-PR2`, YAMLConfig `9.1.0-PR2`, Arc `9.2.0-PR2`, Item Restrictions `9.1.0-PR1`, and Jobs+ `9.2.0-PR1`.
- Converted the item model definitions to item models with `overrides`. The `jobsplustools:experience` and `jobsplustools:potion_charges` range properties are item model predicates on Minecraft 1.21.1, and the potion tint of wands is an item color.
- The fishing line of our fishing rods starts from the hand that holds the rod on Fabric, as Minecraft 1.21.1 only checks for the vanilla fishing rod there.
- **Breaking for addons:** `Identifier` is `ResourceLocation` on Minecraft 1.21.1. Jobs+ Tools' own method names are unchanged.
- **Breaking for addons:** Minecraft 1.21.1 has no `ToolMaterial`, so the tool constructors take a `Tier`. The copper tier is `JobsPlusToolsTiers.COPPER`.
- **Breaking for addons:** Tools extend the vanilla tool classes again (`PickaxeItem`, `AxeItem`, `ShovelItem`, `HoeItem`, `SwordItem`, and `DiggerItem`).

### Removed
- The block outline preview no longer has a high contrast variant, as Minecraft 1.21.1 doesn't have that option.

## [23.1.0] - 2026-12-14

### Added
- Added an `mc-test` case that covers the wand's potion tint and the experience jar's fill level.

### Changed
- Ported Jobs+ Tools from Minecraft 26.3 to Minecraft 26.4 across Fabric and NeoForge:
  - Updated dependencies to Fabric API `0.169.4+26.4`, NeoForge `26.4.0.31-beta`, and NeoForm `26.4-1`.
  - Updated DAQEM library dependencies to Knot `23.2.12`, UILib `23.1.0`, YAMLConfig `23.1.0`, ArcLib `23.2.0`, ItemRestrictions `23.1.0`, and Jobs+ `23.2.0`.
  - Updated build tooling to Fabric Loom `1.20.2` and Gradle `9.9.4`.
  - Updated `supported_minecraft_versions`, `rootProject.name`, the `mc-test` configuration, and the GitHub Actions branch triggers (`publish.yml` → `26.4`, `test.yml` → `26.4-dev`).
- Updated the `ItemTintSources` and `RangeSelectItemModelProperties` mixins to register the wand's potion tint and the experience jar's fill level through the client registries that replaced `ID_MAPPER` in Minecraft 26.4.
- Added the empty block tags `jobsplustools:mineable/trowel`, `mineable/wand`, and `mineable/wrench`. The tools already referenced them, and Minecraft 26.4 no longer loads a world when a referenced tag is missing.
- Replaced the removed `Mth.clamp` with `Math.clamp` in `JobsPlusToolsFishingHook`.

### Fixed
- Fixed wands without a potion showing a black blob at the tip.
- Fixed the `mc-test` tilling cases failing at random when farmland dried out before it was counted.

## [22.1.0] - 2026-12-13

### Added
- Added an `mc-test` suite that covers tilling, log stripping, path making, 3x3 breaking and placing, tree felling, multi-bobber fishing, mode switching, the wrench, recipe unlocking, and the block outline preview on Fabric and NeoForge.

### Changed
- Ported Jobs+ Tools from Minecraft 26.2 to Minecraft 26.3 across Fabric and NeoForge:
  - Updated dependencies to Fabric API `0.169.0+26.3`, Fabric Loader `0.20.1`, NeoForge `26.3.0.119`, NeoForm `26.3-1`, and ModDevGradle `2.0.150`.
  - Updated DAQEM library dependencies to Knot `22.2.11`, UILib `22.1.1`, YAMLConfig `22.1.1`, ArcLib `22.2.1`, ItemRestrictions `22.1.0`, and Jobs+ `22.2.0`.
  - Updated `supported_minecraft_versions`, `rootProject.name`, and the GitHub Actions branch triggers (`publish.yml` → `26.3`, `test.yml` → `26.3-dev`).
- Migrated hatchets, excavators, and harvesters from the removed `AxeItem`, `ShovelItem`, and `HoeItem` classes to `Item.Properties#axe`, `#shovel`, and `#hoe`.
- Harvesters now till their area through the `minecraft:block_transformer` data component instead of the removed `HoeItem.TILLABLES` map. As in vanilla 26.3, holding a shield in the offhand takes priority over tilling, stripping, and path making unless the player is sneaking.
- The block outline preview now selects its render type the same way as the vanilla block outline, because `RenderTypes.lines()` became opaque in Minecraft 26.3.
- Raised the Mixin `compatibilityLevel` to `JAVA_25`.

### Fixed
- Fixed the item restrictions of all trowels failing to load because they used the unknown restriction type `use` instead of `use_item`.
- Fixed recipe advancements never loading, so recipes now unlock in the recipe book when their ingredients are obtained. They moved from the `advancements` to the `advancement` folder and use the `recipes` field required by Minecraft 26.3.
- Fixed the recipe advancements of the copper core and grip referencing the nonexistent item `minecraft:copper`, and those of the stone core, stone grip, and wooden core using the outdated `tag` item predicate syntax.

## [21.1.0] - 2026-07-30

### Changed
- Ported to Minecraft 26.2 (Fabric API `0.156.0+26.2`, Fabric Loader `0.19.3`, NeoForge `26.2.0.37-beta`, Gradle `9.6.1`).
- Replaced Unified Publishing with Mod Publish Plugin.

## [20.1.1] - 2026-05-25

### Fixed
- Fixed the access widener not being declared in `fabric.mod.json`.

## [20.1.0] - 2026-05-20

### Changed
- Ported to Minecraft 26.1.2 and Java 25.
- Replaced Architectury with Knot, Fabric Loom, and ModDevGradle.
- Updated the GitHub Actions workflows.

## [19.1.3] - 2026-05-17

### Fixed
- Fixed shulker boxes losing their contents when placed with a trowel.

## [1.3.4-1.21] - 2026-03-01

### Fixed
- Fixed tools not being enchantable on Minecraft 1.21 by adding the missing item tags.
- Fixed a crash when a multi-block tool broke a block without the player looking at one.

## [19.1.2] - 2026-02-28

### Added
- Added a Brazilian Portuguese translation.

## [19.1.1] - 2026-02-20

### Fixed
- Fixed tools upgraded to netherite keeping the modes and capacities of their diamond version.

## [19.1.0] - 2026-02-19

### Changed
- Reorganized the Gradle setup into shared build and publishing scripts.

### Fixed
- Fixed the archive classifier of the sources jar.

## [19.0.3] - 2026-02-08

### Added
- Harvesters now till soil in the range of their selected mode.

## [19.0.2] - 2025-12-22

### Fixed
- Fixed Unbreaking on fishing rods and the durability damage of wands.

## [19.0.1] - 2025-12-21

### Fixed
- Fixed missing item tags for bows, fishing rods, and the durability enchantments.

## [19.0.0] - 2025-12-20

### Added
- Added copper tools.
- Added wrenches, trowels, experience jars, multi-bobber fishing rods, and wands, including item restrictions.
- Added a block outline that previews all blocks affected by the selected mode.
- Added recipes and recipe advancements for the new items.

### Changed
- Ported to Minecraft 1.21.11.
- Rewrote multi-block and connected block breaking.
- Moved the tool mode and its available modes to an item data component.
- Updated the item textures.

### Fixed
- Fixed a crash on NeoForge.
- Fixed blocks being broken twice.

## [1.3.3-1.21.9] - 2025-10-03

### Changed
- Ported to Minecraft 1.21.9.

## [1.3.3-1.21.6] - 2025-09-15

### Changed
- Ported to Minecraft 1.21.6.

## [1.3.3-1.21.5] - 2025-03-29

### Changed
- Ported to Minecraft 1.21.5.

## [1.3.3-1.21] - 2025-03-26

### Changed
- Improved the block breaking code.

## [1.3.2-1.21] - 2025-03-25

### Fixed
- Fixed an error caused by accessing a private method.

## [1.3.1-1.21] - 2025-02-21

### Fixed
- Fixed item restrictions not working.

## [1.2-1.20.1] - 2025-02-18

### Removed
- Removed unused dependencies on SuperMartijn642's Config Lib and UI Lib.

## [1.3-1.21] - 2025-01-25

### Fixed
- Fixed the remaining problem that kept recipes from loading on Minecraft 1.21.

## [1.2-1.21] - 2025-01-24

### Fixed
- Fixed recipes not loading by moving them to the `recipe` folder used by Minecraft 1.21.

## [1.1-1.21] - 2025-01-24

### Changed
- Ported to Minecraft 1.21 and 1.21.1.

## [1.1-1.20.1] - 2025-01-15

### Fixed
- Fixed blocks not being broken.

## [1.0-1.20.1] - 2024-10-30

### Fixed
- Fixed items not showing in JEI.

## [0.1.1-1.20.1] - 2024-03-12

### Removed
- Removed leftover debug logging.

## [0.1-1.20.1] - 2024-03-11

### Added
- Initial release for Minecraft 1.20.1 with longswords, compound bows, excavators, hammers, hatchets, and harvesters, including recipes, recipe advancements, item restrictions, and textures.
