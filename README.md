# Wearable Relics

By ZacMods. Turns a Totem of Undying or a Beacon into a wearable amulet.

- **Java Edition (Fabric 26.4):** the project at the top of this repo. Amulets go in Trinkets slots. Store text: `CURSEFORGE.md`.
- **Java Edition (Forge 26.4):** the project in `forge/`. Same items and recipes, but Trinkets has no Forge version, so this build has its own Necklace and Pendant slots. It shares textures and data files with the Fabric build.
- **Bedrock Edition (26.60+):** generated from the `bedrock/` folder. Amulets go in armor slots. Store text: `bedrock/CURSEFORGE.md`.

## Getting the builds
GitHub builds all of them automatically on every push (the **Actions** tab). Open the latest finished run and download from *Artifacts*:
- **Wearable-Relics-jar**: contains `wearable-relics-1.0.0+26.4.jar`, the Fabric file you upload to CurseForge.
- **Wearable-Relics-forge-jar**: contains `wearable-relics-forge-1.0.0+26.4.jar`, the Forge file you upload to CurseForge.
- **Wearable-Relics-mcaddon**: contains `Wearable-Relics.mcaddon`, the Bedrock add-on for CurseForge or MCPEDL.

To build locally instead, install Java 25 and run `./gradlew build` (Fabric; the jar ends up in `build/libs/`) or `./gradlew -p forge build` (Forge; the jar ends up in `forge/build/libs/`).

## CurseForge upload settings
- Loader: **Fabric**. Game version: **26.4**. Java: **25**. Environment: **Client and Server**.
- Relations: Fabric API (Required Dependency), Trinkets Updated (Required Dependency).
- Forge file: Loader: **Forge**. Game version: **26.4**. Java: **25**. Environment: **Client and Server**.
- Forge relations: none. It doesn't use Fabric API or Trinkets Updated.

## Bedrock source (`bedrock/`)
| Path | What it is |
|---|---|
| `bedrock/build_packs.py` | Generates both Bedrock packs (items, recipes, models) from the tables at its top. It reuses this repo's Java textures so both editions match |
| `bedrock/main.js` | The add-on's script: putting amulets on, the totem save, beacon effects, the HUD icon |
| `bedrock/hud_screen.json` | Adds the totem icon beside the hearts |
| `bedrock/assets/glyph_E9.png` | The icon itself, as a font character |

To build it yourself: `python3 bedrock/build_packs.py . build/bedrock`, then zip the two pack folders it makes into a `.mcaddon`.

## Java project layout
| Path | What it is |
|---|---|
| `src/main/java/.../WearableRelics.java` | Mod entry point and creative menu entries |
| `src/main/java/.../TotemAmuletHandler.java` | Saves the wearer from death and empties the amulet |
| `src/main/java/.../client/WearableRelicsClient.java` | The totem icon beside the hearts |
| `src/main/java/.../client/ChestplateAwareElement.java` | Moves the worn Beacon necklace out onto a chestplate when one is worn |
| `src/main/java/.../item/BeaconAmuletItem.java` | Applies the effect while worn and removes it when taken off |
| `src/main/resources/data/wearablerelics/recipe/` | All recipes (crafting and smithing) |
| `src/main/resources/data/trinkets/` | Adds the Necklace and Pendant slots to players |
| `src/main/resources/assets/wearablerelics/trinkets/` | How the Beacon Amulet is drawn on the player's chest (the Totem Amulet is only shown beside the hearts; its model is still used by the Bedrock build) |
| `src/main/resources/data/wearablerelics/advancement/` | Recipe book unlock for the Empty Amulet, and the Wearable Relics advancement tab that teaches the recipes |

## Forge project layout (`forge/`)
A separate Gradle build next to the Fabric one. Textures, models, recipes and advancements come from the shared `src/main/resources`; the Trinkets files there are left out. Only these are Forge's own:

| Path | What it is |
|---|---|
| `forge/build.gradle`, `forge/gradle.properties` | Forge version (built on 26.4-67.0.8; the jar accepts any 26.4.x with Forge 67 or newer); which shared files are left out or swapped |
| `forge/src/main/templates/META-INF/mods.toml` | Mod info and dependencies (the Forge version of `fabric.mod.json`) |
| `forge/src/main/java/` | The items and the totem save, plus what Trinkets does on Fabric: the two slots (`RelicSlots`), the Relics panel (`menu/`, `client/RelicsScreen`), syncing to other players (`network/`) and drawing the necklace on the chest (`client/RelicNecklaceLayer`) |
| `forge/src/main/lang/en_us.json` | Forge-only text (slot names, the key binding), added to the shared English file at build time |
| `forge/src/main/resources/` | The Relics panel and button textures, the Necklace slot icon, `pack.mcmeta`, and the Nether Star upgrade recipe using this mod's own `wearablerelics:beacon_level` ingredient |

How the Forge slots work for players: press **G** (changeable in Controls) or click the necklace button in the inventory to open the Relics panel, or just right-click an amulet to put it on. Worn amulets drop on death unless keepInventory is on, like the rest of the inventory.

On Forge a Totem Amulet saves you at the moment you would die, after the game has already played the death sound, so you hear that sound just before the totem one.

## Things to test in-game first
Do these on both the Fabric and the Forge jar. On Forge, also: open the panel with G and with the inventory button (with the recipe book open and closed), shift-click amulets in and out, and check another player can see your Beacon necklace.

1. Craft an Empty Amulet, then make a Totem Amulet at the Smithing Table with the left slot empty.
2. Wear it, then die (for example, jump off a tall tower in Survival). You should survive, see the totem animation, and the slot should now hold an Empty Amulet.
3. Make a Beacon Amulet with each material and check the tooltip and the effect icon. Take it off and the effect should disappear.
4. Upgrade it with a Nether Star and check that the effect becomes level II and the amulet shimmers.
5. Pick up a chain: the Empty Amulet should appear in the recipe book, and a Wearable Relics tab should appear in Advancements (L).
6. Wear a Totem Amulet in Survival: a small totem icon should appear just left of your hearts, and disappear once it saves you.
7. Wear both and check in third person (F5) that only the Beacon Amulet shows on your chest, with and without a chestplate (and with an Elytra).

## Minecraft versions

Each jar works with one Minecraft version (and that version's hotfixes, like 26.4.1). The jar name ends in the version it's for. The Forge jars are built from the `forge-<version>` branches (for example `forge-26.4`).

| Minecraft | Branch | Jar name ends in |
|---|---|---|
| 26.4 | `main` | `+26.4.jar` |
| 26.3 | `26.3` | `+26.3.jar` |
| 26.2 | `26.2` | `+26.2.jar` |
| 26.1 | `26.1` | `+26.1.jar` |

To build an older version, run the build on its branch (Actions tab → pick the branch), or check the branch out and run `./gradlew build`.

When the next Minecraft version comes out, first copy `main` to a branch named after the current version (for example `26.4`), then update `main` to the new version. Players on older versions can keep using the older files on CurseForge.
