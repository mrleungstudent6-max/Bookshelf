# Bookshelf [![](http://cf.way2muchnoise.eu/228525.svg)](https://minecraft.curseforge.com/projects/bookshelf) [![](http://cf.way2muchnoise.eu/versions/228525.svg)](https://minecraft.curseforge.com/projects/bookshelf)

Bookshelf provides code, frameworks, and utilities that other mods can use. Many mods make use of Bookshelf and it's shared code to power their own mods.

## Why use a library mod?
Library mods like Bookshelf allow many seemingly unrelated mods to share parts of the same reusable code base. This reduces the amount of time and effort required to develop certain mods and features. The shared code is also tested in a wider range of circumstances and communities which can lead to less bugs and a lower performance impact.

## Feature List
- Improved registry manager.
- Tile Entity with Client Syncing
- [Serialization for JSON/Network/NBT](https://github.com/Darkhax-Minecraft/Bookshelf/blob/1.16.3/src/main/java/net/darkhax/bookshelf/serialization/Serializers.java)
- [Utility Functions](https://github.com/Darkhax-Minecraft/Bookshelf/tree/1.16.3/src/main/java/net/darkhax/bookshelf/util)
- [New Recipe Types](https://github.com/Darkhax-Minecraft/Bookshelf/wiki/Data-Packs#recipe-types)
- [New Ingredient Types](https://github.com/Darkhax-Minecraft/Bookshelf/wiki/Data-Packs#ingredients)
- [New Loot Conditions](https://github.com/Darkhax-Minecraft/Bookshelf/wiki/Data-Packs#loot-conditions)
- [New Loot Modifiers](https://github.com/Darkhax-Minecraft/Bookshelf/wiki/Data-Packs#global-loot-modifiers)
- [New Item Predicates](https://github.com/Darkhax-Minecraft/Bookshelf/wiki/Data-Packs#item-predicates)
- [Debug Commands](https://github.com/Darkhax-Minecraft/Bookshelf/wiki/Commands)

## New commands
These commands are not in the original version of Bookshelf.

- `/bookshelf doctor` lists the mods that use Bookshelf and checks if they accept the installed version.
- `/bookshelf loot <table>` lists the items of a loot table and the chance of getting them. It needs permission level 2.
- `/bookshelf hand GIVE`, `RECIPE` and `LOOT_TABLE` turn the held item into a command, a recipe file, or a loot table file.
  Recipes do not include NBT data, because the game does not support it.
- Text for Traditional Chinese (Hong Kong) was added.

## Fabric Version
This branch is a port of the Forge version for Minecraft 1.16.5 to Minecraft 1.14, 1.14.1, 1.14.2 and 1.14.3. One file works with all of these versions. It needs Fabric Loader 0.11.3 or newer and [Fabric API](https://modrinth.com/mod/fabric-api) 0.3.0 or newer. For Minecraft 1.14 and 1.14.1, use Fabric API 0.3.0-pre+build.157a, because the version for 1.14 (0.2.7) does not have the needed modules. The modules that Fabric API does not have for these versions are included in the mod. The data pack features have the same names and options as the Forge version. The following things are different.

- Global loot modifiers are a part of Bookshelf. They are read from `data/<namespace>/loot_modifiers` and must be listed in `data/forge/loot_modifiers/global_loot_modifiers.json` or `data/bookshelf/loot_modifiers/global_loot_modifiers.json`.
- `bookshelf:nbt` and `bookshelf:compound` replace the `forge:nbt` and `forge:compound` ingredients.
- The tool ingredients use the Fabric tool tags, for example `fabric:axes`.
- `bookshelf:check_forge_energy` only works with mods that add an energy provider using `CheckEnergy.addProvider`, because there is no common energy system for this version of Fabric.
- Inventories use the vanilla `Container` class.
- The smithing recipes, the `bookshelf:enchant_vanishable` ingredient, the attribute serializer and the font utilities are not available, because Minecraft added the features they need in 1.16.
- Blocks are rendered using the GL matrix, and `RenderUtils.findRenderType` returns a `BlockLayer`, because Minecraft added the current rendering system in 1.15.
- Clicking the output of the hand command puts it in the chat box instead of the clipboard.
- Fabric does not have tags for enchantments, potions, or tile entities, so the serializers for these tags are not available.

## Building
There are no official mappings for these versions, so the mod is compiled against Minecraft 1.14.4. Code that changed in 1.14.4 is not used directly. Run `./gradlew build` using Java 16 or 17. The mod will be in `build/libs`. The game itself can use Java 8.
