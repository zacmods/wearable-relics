"""Generates the Wearable Relics Bedrock add-on (behavior pack + resource pack).

Usage: python3 build_packs.py <java_project_dir> <output_dir>
Art (icons, worn texture, worn models) is reused from the Java project so both editions match.
"""
import json
import os
import shutil
import sys

JAVA = sys.argv[1]
OUT = sys.argv[2]
NS = "wearablerelics"
JA = f"{JAVA}/src/main/resources/assets/{NS}"

BP = f"{OUT}/Wearable Relics BP"
RP = f"{OUT}/Wearable Relics RP"

VERSION = [1, 0, 0]
MIN_ENGINE = [1, 26, 60]
BP_UUID = "16704463-2cc7-45e7-9f62-f9b73c0d2565"
BP_DATA_UUID = "5fcb8e5a-ea9a-4016-a036-0d06124defa2"
BP_SCRIPT_UUID = "3b0f6c2e-8d4a-4f1e-9a57-6c2d1e8b4f90"
RP_UUID = "90a950c2-6798-4385-b525-c950f6c97b42"
RP_DATA_UUID = "82638509-01b7-4211-bb0e-5958a2a37f77"

ITEM_FORMAT = "1.26.50"
RECIPE_FORMAT = "1.20.10"

# Armor slot -> (Bedrock wearable slot, protection = matching netherite piece)
SLOTS = {
    "head": ("slot.armor.head", 3),
    "chest": ("slot.armor.chest", 8),
    "legs": ("slot.armor.legs", 6),
    "feet": ("slot.armor.feet", 3),
}

# Block -> effect (Bedrock effect id, display name)
EFFECTS = [
    ("speed", "Speed", "minecraft:emerald_block"),
    ("haste", "Haste", "minecraft:gold_block"),
    ("jump_boost", "Jump Boost", "minecraft:iron_block"),
    ("regeneration", "Regeneration", "minecraft:amethyst_block"),
    ("resistance", "Resistance", "minecraft:netherite_block"),
    ("strength", "Strength", "minecraft:diamond_block"),
]
ROMAN = {1: "I", 2: "II"}


def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def item(identifier, name, icon, *, rarity="common", category="equipment", hidden=False,
         wearable=None, glint=False, tags=(), use_button=False):
    desc = {"identifier": identifier,
            "menu_category": {"category": "none" if hidden else category}}
    if hidden:
        desc["menu_category"]["is_hidden_in_commands"] = True
    comps = {
        "minecraft:display_name": {"value": name},
        "minecraft:icon": icon,
        "minecraft:max_stack_size": 1,
        "minecraft:rarity": rarity,
        "minecraft:tags": {"tags": list(tags)},
    }
    if wearable:
        slot, protection = wearable
        comps["minecraft:wearable"] = {"slot": slot, "protection": protection}
    if glint:
        comps["minecraft:glint"] = True
    if use_button:
        comps["minecraft:interact_button"] = "Put On"
    return {"format_version": ITEM_FORMAT, "minecraft:item": {"description": desc, "components": comps}}


# ---------------------------------------------------------------- items
amulets = {}   # base id -> info for the script
worn = {}      # worn id -> info for the script


def add_amulet(short, name, icon, kind, rarity, effect=None, level=None):
    base_id = f"{NS}:{short}"
    glint = level == 2
    tags = [f"{NS}:amulet", f"{NS}:{kind}_amulet"]
    w(f"{BP}/items/{short}.json", item(base_id, name, icon, rarity=rarity, glint=glint,
                                         tags=tags, use_button=True))
    info = {"kind": kind, "name": name}
    if effect:
        info.update({"effect": effect, "level": level})
    amulets[base_id] = info
    for slot_key, wear in SLOTS.items():
        worn_short = f"{short}_worn_{slot_key}"
        w(f"{BP}/items/worn/{worn_short}.json",
          item(f"{NS}:{worn_short}", name, icon, rarity=rarity, hidden=True, wearable=wear,
               glint=glint, tags=tags + [f"{NS}:worn"]))
        worn[f"{NS}:{worn_short}"] = dict(info, base=base_id, slot=slot_key)


w(f"{BP}/items/empty_amulet.json",
  item(f"{NS}:empty_amulet", "Empty Amulet", "wearablerelics_empty_amulet", tags=[f"{NS}:amulet"]))
add_amulet("totem_amulet", "Totem Amulet", "wearablerelics_totem_amulet", "totem", "uncommon")
for eff, label, _ in EFFECTS:
    for lvl in (1, 2):
        add_amulet(f"beacon_amulet_{eff}_{lvl}", f"Beacon Amulet ({label} {ROMAN[lvl]})",
                   "wearablerelics_beacon_amulet", "beacon", "rare", effect=eff, level=lvl)

# ---------------------------------------------------------------- recipes
R = f"{BP}/recipes"


def shapeless(rid, ingredients, result, unlock):
    return {"format_version": RECIPE_FORMAT, "minecraft:recipe_shapeless": {
        "description": {"identifier": f"{NS}:{rid}"},
        "tags": ["crafting_table"],
        "ingredients": [{"item": i} for i in ingredients],
        "unlock": [{"item": unlock}],
        "result": {"item": result}}}


w(f"{R}/empty_amulet.json", {"format_version": RECIPE_FORMAT, "minecraft:recipe_shaped": {
    "description": {"identifier": f"{NS}:empty_amulet"},
    "tags": ["crafting_table"],
    "pattern": ["C C", "C C", " G "],
    "key": {"C": {"item": "minecraft:chain"}, "G": {"item": "minecraft:gold_ingot"}},
    "unlock": [{"item": "minecraft:chain"}],
    "result": {"item": f"{NS}:empty_amulet"}}})

w(f"{R}/totem_amulet.json", shapeless(
    "totem_amulet", [f"{NS}:empty_amulet", "minecraft:totem_of_undying"], f"{NS}:totem_amulet",
    f"{NS}:empty_amulet"))

for eff, _, block in EFFECTS:
    # Create: Empty Amulet + Beacon + block
    w(f"{R}/beacon/{eff}.json", shapeless(
        f"beacon_amulet_{eff}", [f"{NS}:empty_amulet", "minecraft:beacon", block],
        f"{NS}:beacon_amulet_{eff}_1", f"{NS}:empty_amulet"))
    # Upgrade: level I + Nether Star -> level II
    w(f"{R}/beacon/upgrade_{eff}.json", shapeless(
        f"beacon_amulet_{eff}_upgrade", [f"{NS}:beacon_amulet_{eff}_1", "minecraft:nether_star"],
        f"{NS}:beacon_amulet_{eff}_2", f"{NS}:beacon_amulet_{eff}_1"))
    # Change effect: any other Beacon Amulet of the same level + this block
    for other, _, _ in EFFECTS:
        if other == eff:
            continue
        for lvl in (1, 2):
            w(f"{R}/beacon/change/{other}_{lvl}_to_{eff}.json", shapeless(
                f"beacon_amulet_{other}_{lvl}_to_{eff}", [f"{NS}:beacon_amulet_{other}_{lvl}", block],
                f"{NS}:beacon_amulet_{eff}_{lvl}", f"{NS}:beacon_amulet_{other}_{lvl}"))

# ---------------------------------------------------------------- script data table
os.makedirs(f"{BP}/scripts", exist_ok=True)
with open(f"{BP}/scripts/data.js", "w") as f:
    f.write("// Generated by build_packs.py. Lists every amulet item and its worn versions.\n")
    f.write(f"export const AMULETS = {json.dumps(amulets, indent=2)};\n\n")
    f.write(f"export const WORN = {json.dumps(worn, indent=2)};\n\n")
    f.write(f'export const EMPTY_AMULET = "{NS}:empty_amulet";\n')
shutil.copy(f"{os.path.dirname(os.path.abspath(__file__))}/main.js", f"{BP}/scripts/main.js")

# ---------------------------------------------------------------- manifests
w(f"{BP}/manifest.json", {
    "format_version": 2,
    "header": {"name": "Wearable Relics (Behavior)", "description": "Wear a Totem of Undying or a Beacon as an amulet. By ZacMods.",
               "uuid": BP_UUID, "version": VERSION, "min_engine_version": MIN_ENGINE},
    "modules": [
        {"type": "data", "uuid": BP_DATA_UUID, "version": VERSION},
        {"type": "script", "language": "javascript", "uuid": BP_SCRIPT_UUID, "version": VERSION,
         "entry": "scripts/main.js"}],
    "dependencies": [
        {"uuid": RP_UUID, "version": VERSION},
        {"module_name": "@minecraft/server", "version": "2.11.0"},
        {"module_name": "@minecraft/server-ui", "version": "2.3.0"}],
    "metadata": {"authors": ["ZacMods"], "license": "MIT"}})

w(f"{RP}/manifest.json", {
    "format_version": 2,
    "header": {"name": "Wearable Relics (Resources)", "description": "Textures and models for Wearable Relics. By ZacMods.",
               "uuid": RP_UUID, "version": VERSION, "min_engine_version": MIN_ENGINE},
    "modules": [{"type": "resources", "uuid": RP_DATA_UUID, "version": VERSION}],
    "dependencies": [{"uuid": BP_UUID, "version": VERSION}],
    "metadata": {"authors": ["ZacMods"], "license": "MIT"}})

# ---------------------------------------------------------------- resource pack: textures
os.makedirs(f"{RP}/textures/items", exist_ok=True)
tex = {}
for name in ["empty_amulet", "totem_amulet", "beacon_amulet"]:
    shutil.copy(f"{JA}/textures/item/{name}.png", f"{RP}/textures/items/{NS}_{name}.png")
    tex[f"{NS}_{name}"] = {"textures": f"textures/items/{NS}_{name}"}
w(f"{RP}/textures/item_texture.json",
  {"resource_pack_name": "wearablerelics", "texture_name": "atlas.items", "texture_data": tex})

os.makedirs(f"{RP}/textures/entity/{NS}", exist_ok=True)
shutil.copy(f"{JA}/textures/block/worn_amulets.png", f"{RP}/textures/entity/{NS}/worn_amulets.png")
for pack in (BP, RP):
    shutil.copy(f"{JA}/icon.png", f"{pack}/pack_icon.png")

# HUD icon beside the hearts: a font glyph (U+E900) plus a small addition to the HUD layout
TOOLS = os.path.dirname(os.path.abspath(__file__))
os.makedirs(f"{RP}/font", exist_ok=True)
shutil.copy(f"{TOOLS}/assets/glyph_E9.png", f"{RP}/font/glyph_E9.png")
os.makedirs(f"{RP}/ui", exist_ok=True)
shutil.copy(f"{TOOLS}/hud_screen.json", f"{RP}/ui/hud_screen.json")

# ---------------------------------------------------------------- resource pack: worn necklace models
Z_FORWARD = 0.25  # extra push off the chest so pendants clear a chestplate


def java_to_bedrock_cubes(java_model_path):
    """Java model space: (8,8,8) = top-front-centre of torso, +y up, +z out of chest.
    Bedrock entity space: torso is x -4..4, y 12..24, z -2..2, front faces -z."""
    els = json.load(open(java_model_path))["elements"]
    cubes = []
    for e in els:
        (x0, y0, z0), (x1, y1, z1) = e["from"], e["to"]
        bx0, bx1 = x0 - 8, x1 - 8
        by0, by1 = y0 + 16, y1 + 16
        bz0, bz1 = 6 - z1 - Z_FORWARD, 6 - z0 - Z_FORWARD
        side = e["faces"]["north"]["uv"]
        front = e["faces"]["south"]["uv"]

        def face(uv):
            return {"uv": [uv[0], uv[1]], "uv_size": [uv[2] - uv[0], uv[3] - uv[1]]}
        uv = {f: face(side) for f in ["north", "south", "east", "west", "up", "down"]}
        uv["north"] = face(front)  # Bedrock's north face points out of the chest
        cubes.append({"origin": [round(bx0, 3), round(by0, 3), round(bz0, 3)],
                      "size": [round(bx1 - bx0, 3), round(by1 - by0, 3), round(bz1 - bz0, 3)],
                      "uv": uv})
    return cubes


geos = []
for kind, java_name in [("totem", "worn_totem_necklace"), ("beacon", "worn_beacon_necklace")]:
    geos.append({
        "description": {"identifier": f"geometry.{NS}.{kind}_necklace",
                        "texture_width": 16, "texture_height": 16,
                        "visible_bounds_width": 2, "visible_bounds_height": 3,
                        "visible_bounds_offset": [0, 1.5, 0]},
        "bones": [{"name": "body", "pivot": [0, 24, 0],
                   "cubes": java_to_bedrock_cubes(f"{JA}/models/item/{java_name}.json")}]})
w(f"{RP}/models/entity/{NS}_necklaces.geo.json", {"format_version": "1.12.0", "minecraft:geometry": geos})

w(f"{RP}/render_controllers/{NS}.render_controllers.json", {
    "format_version": "1.8.0",
    "render_controllers": {f"controller.render.{NS}.necklace": {
        "geometry": "Geometry.default",
        "materials": [{"*": "Material.default"}],
        "textures": ["Texture.default"]}}})

for worn_id, info in worn.items():
    short = worn_id.split(":")[1]
    w(f"{RP}/attachables/{short}.json", {
        "format_version": "1.10.0",
        "minecraft:attachable": {"description": {
            "identifier": worn_id,
            "materials": {"default": "armor"},
            "textures": {"default": f"textures/entity/{NS}/worn_amulets"},
            "geometry": {"default": f"geometry.{NS}.{info['kind']}_necklace"},
            "render_controllers": [f"controller.render.{NS}.necklace"]}}})

print(f"items: {1 + len(amulets) + len(worn)}  recipes: {sum(len(fs) for _, _, fs in os.walk(R))}  attachables: {len(worn)}")
