# Wearable Relics

**Wear your Totem of Undying and your Beacon around your neck.**

Wearable Relics turns two of Minecraft's most powerful items into amulets. You wear them in accessory slots, so they stay active without taking up your offhand or an inventory slot.

## Totem Amulet
Wear it in the **Necklace** slot. While it's on, a small totem icon shows just left of your hearts, so you always know you're protected. When you would die, it saves you exactly like a Totem of Undying: you get Regeneration II, Absorption II, Fire Resistance and the totem animation.

- A Totem held in your hand is always used first, so the amulet's charge isn't wasted.
- Once used, the amulet turns back into an **Empty Amulet** that stays in the slot. Add a new Totem at a Smithing Table to recharge it.
- Like a vanilla Totem, it doesn't protect you from the void or `/kill`.

## Beacon Amulet
Wear it in the **Pendant** slot to get one beacon effect, wherever you are.

- The effect only works while you're **wearing** it. Holding it or carrying it in your inventory does nothing.
- Only the wearer gets the effect.
- It starts at **level I**. Add a **Nether Star** at a Smithing Table to upgrade it to **level II**. Level II amulets shimmer.
- You can change the effect at any time at a Smithing Table by using a different block. Changing the effect keeps the amulet's level.

You can wear both amulets at the same time. The Beacon Amulet shows on your character's chest; the Totem Amulet shows as the icon beside your hearts instead.

## Crafting

**Empty Amulet** (crafting table)
```
Chain  .     Chain
Chain  .     Chain
.     Gold   .
```
Any chain works, iron or copper. The recipe shows in your recipe book once you pick up a chain.

**In-game help:** a **Wearable Relics** advancement tab walks you through every step below, with the recipe in each advancement's description. Recipe viewers like EMI, JEI and REI also show all the recipes.

**Everything else is made at a Smithing Table** (left slot / middle slot / right slot):

| Make | Left slot | Middle slot | Right slot |
|---|---|---|---|
| Totem Amulet | *(empty)* | Empty Amulet | Totem of Undying |
| Beacon Amulet | Beacon | Empty Amulet | Material (see below) |
| Change effect | *(empty)* | Beacon Amulet | Material (see below) |
| Upgrade to level II | *(empty)* | Beacon Amulet (level I) | Nether Star |

| Material | Effect |
|---|---|
| Block of Emerald | Speed |
| Block of Gold | Haste |
| Block of Iron | Jump Boost |
| Block of Amethyst | Regeneration |
| Block of Netherite | Resistance |
| Block of Diamond | Strength |

## Requirements
- Minecraft **26.4**, Fabric Loader or Forge
- [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) (Fabric only)
- [Trinkets Updated](https://www.curseforge.com/minecraft/mc-mods/trinkets-updated) (adds the Necklace and Pendant slots; Fabric only, the Forge version has these slots built in: press G or use the button in your inventory)

Install on **both the client and the server**.

## For pack makers
All recipes are normal data-pack JSON in `data/wearablerelics/recipe/`, so you can change which material gives which effect. The effect is stored as an item component (`wearablerelics:beacon_effect`, any effect ID), so a data pack can even add effects beyond the six beacon ones.
