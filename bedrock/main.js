// Wearable Relics for Bedrock, by ZacMods.
// Amulets are worn in armor slots. Each slot gives the same armor points as the netherite piece
// it replaces, plus the amulet's power. Only one Totem Amulet and one Beacon Amulet work at a time.

import { world, system, EquipmentSlot, GameMode, ItemStack } from "@minecraft/server";
import { ActionFormData } from "@minecraft/server-ui";
import { AMULETS, WORN, EMPTY_AMULET } from "./data.js";

// Slot order is also the order used when picking a free slot automatically: most protection first.
const SLOTS = [
  { key: "chest", slot: EquipmentSlot.Chest, label: "Chest", armor: 8 },
  { key: "legs", slot: EquipmentSlot.Legs, label: "Legs", armor: 6 },
  { key: "head", slot: EquipmentSlot.Head, label: "Head", armor: 3 },
  { key: "feet", slot: EquipmentSlot.Feet, label: "Feet", armor: 3 },
];

const TOTEM_ITEM = "minecraft:totem_of_undying";

// Beacon effect timing, in ticks: each refresh lasts 15 s and is topped up once under 10 s.
const EFFECT_DURATION = 300;
const REFRESH_BELOW = 200;

// ------------------------------------------------------------------ helpers

function wornIdFor(baseId, slotKey) {
  return `${baseId}_worn_${slotKey}`;
}

/** Turns a worn amulet back into the normal item; anything else is returned unchanged. */
function toBaseItem(stack) {
  if (!stack) return stack;
  const info = WORN[stack.typeId];
  if (!info) return stack;
  const base = new ItemStack(info.base, 1);
  if (stack.nameTag) base.nameTag = stack.nameTag;
  return base;
}

/** Finds the first worn amulet of a kind ("totem" or "beacon"), skipping one slot if given. */
function findWorn(equippable, kind, skipSlot) {
  for (const s of SLOTS) {
    if (s.slot === skipSlot) continue;
    const stack = equippable.getEquipment(s.slot);
    const info = stack ? WORN[stack.typeId] : undefined;
    if (info && info.kind === kind) return { ...s, stack, info };
  }
  return undefined;
}

/** Puts an item in the player's inventory, or drops it at their feet if there's no room. */
function giveOrDrop(player, stack) {
  const container = player.getComponent("minecraft:inventory")?.container;
  const leftover = container ? container.addItem(stack) : stack;
  if (leftover) player.dimension.spawnItem(leftover, player.location);
}

function notify(player, message) {
  player.sendMessage(`§e${message}`);
}

// ------------------------------------------------------------------ putting amulets on

function equip(player, heldStack, target) {
  const info = AMULETS[heldStack.typeId];
  const equippable = player.getComponent("minecraft:equippable");
  if (!info || !equippable) return;

  if (findWorn(equippable, info.kind, target.slot)) {
    notify(player, info.kind === "totem"
      ? "You can only wear one Totem Amulet at a time."
      : "You can only wear one Beacon Amulet at a time.");
    return;
  }

  const previous = equippable.getEquipment(target.slot);
  const wornStack = new ItemStack(wornIdFor(heldStack.typeId, target.key), 1);
  if (heldStack.nameTag) wornStack.nameTag = heldStack.nameTag;

  equippable.setEquipment(target.slot, wornStack);
  // Whatever was in that armor slot goes into the hand the amulet came from, like swapping armor.
  equippable.setEquipment(EquipmentSlot.Mainhand, toBaseItem(previous));
  player.playSound("armor.equip_netherite");
}

function showSlotMenu(player, heldStack) {
  const equippable = player.getComponent("minecraft:equippable");
  const form = new ActionFormData()
    .title(heldStack.nameTag ?? AMULETS[heldStack.typeId].name)
    .body("Choose the armor slot to wear it in. Anything already there goes to your hand.");
  for (const s of SLOTS) {
    const current = equippable.getEquipment(s.slot);
    const now = current ? (current.nameTag ?? WORN[current.typeId]?.name ?? prettyName(current.typeId)) : "empty";
    form.button(`${s.label} (+${s.armor} armor)\n§8${now}`);
  }
  form.show(player).then((response) => {
    if (response.canceled || response.selection === undefined || !player.isValid) return;
    // Make sure they're still holding the same amulet after closing the menu.
    const held = player.getComponent("minecraft:equippable")?.getEquipment(EquipmentSlot.Mainhand);
    if (!held || held.typeId !== heldStack.typeId) return;
    equip(player, held, SLOTS[response.selection]);
  });
}

function prettyName(typeId) {
  const name = typeId.split(":")[1] ?? typeId;
  return name.split("_").map((w) => w.charAt(0).toUpperCase() + w.slice(1)).join(" ");
}

world.afterEvents.itemUse.subscribe((event) => {
  const player = event.source;
  const stack = event.itemStack;
  if (!stack || !AMULETS[stack.typeId]) return;

  if (player.isSneaking) {
    showSlotMenu(player, stack);
    return;
  }

  const equippable = player.getComponent("minecraft:equippable");
  if (!equippable) return;
  const free = SLOTS.find((s) => !equippable.getEquipment(s.slot));
  if (!free) {
    notify(player, "Your armor slots are full. Sneak and use the amulet to swap it with a piece of armor.");
    return;
  }
  equip(player, stack, free);
});

// ------------------------------------------------------------------ Totem Amulet: cheating death

// Damage causes armor reduces. For anything else the hit is treated at full strength, which can only
// make the totem trigger a little early, never too late.
const ARMORED_CAUSES = new Set([
  "entityAttack", "projectile", "entityExplosion", "blockExplosion", "contact", "fireworks", "ramAttack",
]);
// Like a real Totem of Undying, the amulet doesn't help against /kill.
const UNSAVEABLE_CAUSES = new Set(["override", "selfDestruct"]);

const pendingHits = new Set();

/** Estimates the damage left after armor and Resistance. Errs on the high side. */
function estimateDamage(player, equippable, damage, cause) {
  let result = damage;
  if (ARMORED_CAUSES.has(cause)) {
    const armor = equippable.totalArmor;
    const toughness = equippable.totalToughness;
    const reduction = Math.min(20, Math.max(armor / 5, armor - damage / (2 + toughness / 4))) / 25;
    result *= 1 - reduction;
  }
  const resistance = player.getEffect("resistance");
  if (resistance && cause !== "override") {
    result *= Math.max(0, 1 - 0.2 * (resistance.amplifier + 1));
  }
  return result;
}

function holdsRealTotem(equippable) {
  return equippable.getEquipment(EquipmentSlot.Mainhand)?.typeId === TOTEM_ITEM
    || equippable.getEquipment(EquipmentSlot.Offhand)?.typeId === TOTEM_ITEM;
}

world.beforeEvents.entityHurt.subscribe((event) => {
  const player = event.hurtEntity;
  if (player.typeId !== "minecraft:player") return;
  const cause = event.damageSource.cause;
  if (UNSAVEABLE_CAUSES.has(cause)) return;

  const health = player.getComponent("minecraft:health");
  const equippable = player.getComponent("minecraft:equippable");
  if (!health || !equippable) return;

  // Can't be fatal even before armor: nothing to do.
  if (health.currentValue - event.damage > 0) return;
  // A Totem of Undying in either hand is used first, so the amulet is saved for later.
  if (holdsRealTotem(equippable)) return;
  if (!findWorn(equippable, "totem")) return;

  // This hit might be fatal. Stop it and settle it next tick, where the world can be changed.
  event.cancel = true;
  if (pendingHits.has(player.id)) return; // a second hit in the same tick is ignored
  pendingHits.add(player.id);

  const finalDamage = estimateDamage(player, equippable, event.damage, cause);
  system.run(() => {
    pendingHits.delete(player.id);
    if (player.isValid) settleHit(player, finalDamage, cause);
  });
});

function settleHit(player, finalDamage, cause) {
  const health = player.getComponent("minecraft:health");
  const equippable = player.getComponent("minecraft:equippable");
  if (!health || !equippable) return;

  const remaining = health.currentValue - finalDamage;
  if (remaining > 0) {
    // Armor would have saved them: apply the reduced hit ourselves and keep the totem.
    health.setCurrentValue(remaining);
    player.playSound("game.player.hurt");
    return;
  }

  const worn = findWorn(equippable, "totem");
  if (!worn) {
    // The amulet was taken off in the meantime: let the hit land for real.
    player.applyDamage(Math.max(finalDamage, health.currentValue), { cause });
    return;
  }

  // Spend the totem. The armor slot is cleared and the Empty Amulet goes back to the inventory.
  equippable.setEquipment(worn.slot, undefined);
  const empty = new ItemStack(EMPTY_AMULET, 1);
  if (worn.stack.nameTag) empty.nameTag = worn.stack.nameTag;
  giveOrDrop(player, empty);

  health.setCurrentValue(1);
  for (const effect of player.getEffects()) player.removeEffect(effect.typeId);
  player.addEffect("regeneration", 800, { amplifier: 1 });
  player.addEffect("absorption", 100, { amplifier: 1 });
  player.addEffect("fire_resistance", 800, { amplifier: 0 });

  const at = { x: player.location.x, y: player.location.y + 1, z: player.location.z };
  player.dimension.playSound("random.totem", at);
  player.dimension.spawnParticle("minecraft:totem_particle", at);
  notify(player, "Your Totem Amulet saved you! It's now an Empty Amulet.");
}

// ------------------------------------------------------------------ HUD icon next to the hearts

// The resource pack's HUD shows a small totem icon beside the hearts. The script tells it when to
// show by sending a title that starts with this key; the HUD hides those titles and remembers the
// last one, so other titles on screen never make the icon flicker.
const HUD_KEY = "wr:totem";
const HUD_ICON = "\uE900";
const hudShown = new Map(); // player id -> whether the icon is currently shown

function updateHudIcon(player, equippable) {
  const mode = player.getGameMode();
  const heartsVisible = mode === GameMode.Survival || mode === GameMode.Adventure;
  const show = heartsVisible && !!findWorn(equippable, "totem");
  if ((hudShown.get(player.id) ?? false) === show) return;
  try {
    player.onScreenDisplay.setTitle(show ? HUD_KEY + HUD_ICON : HUD_KEY,
      { fadeInDuration: 0, stayDuration: 1, fadeOutDuration: 0 });
    hudShown.set(player.id, show);
  } catch {
    // The player may be mid-load; try again on the next check.
  }
}

// A fresh HUD (joining, respawning) starts without the icon; resend once the screen has loaded.
world.afterEvents.playerSpawn.subscribe(({ player }) => {
  const id = player.id;
  system.runTimeout(() => hudShown.set(id, false), 40);
});

// ------------------------------------------------------------------ upkeep: effects and cleanup

const appliedEffect = new Map(); // player id -> { effect, amplifier }

function removeOurEffect(player, applied) {
  const current = player.getEffect(applied.effect);
  if (current && current.amplifier === applied.amplifier && current.duration <= EFFECT_DURATION) {
    player.removeEffect(applied.effect);
  }
}

function updateBeacon(player, equippable) {
  const worn = findWorn(equippable, "beacon");
  const previous = appliedEffect.get(player.id);

  if (!worn) {
    if (previous) {
      removeOurEffect(player, previous);
      appliedEffect.delete(player.id);
    }
    return;
  }

  const effect = worn.info.effect;
  const amplifier = worn.info.level - 1;
  if (previous && (previous.effect !== effect || previous.amplifier !== amplifier)) {
    removeOurEffect(player, previous);
  }

  // Leave stronger or longer effects (potions, real beacons) alone; only top ours up.
  const current = player.getEffect(effect);
  const needsRefresh = !current
    || current.amplifier < amplifier
    || (current.amplifier === amplifier && current.duration < REFRESH_BELOW);
  if (needsRefresh) {
    player.addEffect(effect, EFFECT_DURATION, { amplifier, showParticles: false });
  }
  appliedEffect.set(player.id, { effect, amplifier });
}

/** Only one Totem Amulet and one Beacon Amulet may be worn. Extras are moved to the inventory. */
function enforceOneOfEach(player, equippable) {
  for (const kind of ["totem", "beacon"]) {
    const first = findWorn(equippable, kind);
    if (!first) continue;
    let extra = findWorn(equippable, kind, first.slot);
    while (extra) {
      equippable.setEquipment(extra.slot, undefined);
      giveOrDrop(player, toBaseItem(extra.stack));
      notify(player, kind === "totem"
        ? "You can only wear one Totem Amulet at a time."
        : "You can only wear one Beacon Amulet at a time.");
      extra = findWorn(equippable, kind, first.slot);
    }
  }
}

/** A worn amulet that ends up back in the inventory (taken off by hand) turns into the normal item. */
function restoreUnworn(player) {
  const container = player.getComponent("minecraft:inventory")?.container;
  if (!container) return;
  for (let i = 0; i < container.size; i++) {
    const stack = container.getItem(i);
    if (stack && WORN[stack.typeId]) container.setItem(i, toBaseItem(stack));
  }
}

let tick = 0;
system.runInterval(() => {
  tick++;
  for (const player of world.getAllPlayers()) {
    if (!player.isValid) continue;
    const equippable = player.getComponent("minecraft:equippable");
    if (!equippable) continue;
    restoreUnworn(player);
    enforceOneOfEach(player, equippable);
    if (tick % 2 === 0) updateBeacon(player, equippable);
    updateHudIcon(player, equippable);
  }
}, 10);

world.afterEvents.playerLeave.subscribe((event) => {
  appliedEffect.delete(event.playerId);
  hudShown.delete(event.playerId);
});
