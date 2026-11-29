#!/usr/bin/env python3
import json
import struct
from pathlib import Path
from zipfile import ZipFile
import sys

ROOT = Path(__file__).resolve().parents[1]
JARS = sorted(p for p in (ROOT / "build/libs").glob("*.jar")
              if not any(s in p.name for s in ("-sources", "-javadoc", "-dev")))

TEXTURES = (
    "agitated_one", "almighty", "burrower", "cave_jar", "ceiling_dweller",
    "colossus", "death", "dredge", "fear", "howler", "hunter", "lurker",
    "mimic", "null", "null_apostle", "observer", "pilgrim", "stalker",
    "stillborn_statue",
)
NIGHTMARE_TEXTURES = (
    "watcher", "hound", "wardened", "false_survivor", "unbound",
)
SOUNDS = (
    "null_presence", "fear_presence", "death_presence", "almighty_presence",
    "null_apostle_whisper", "cavejar_stalk", "stalker_breath", "observer_click",
    "hunter_stalk", "burrower_rise", "mimic_reveal", "stillborn_stone",
    "agitated_warning", "lurker_breath", "howler_call", "dredge_crawl",
    "pilgrim_breath", "ceiling_crawl", "colossus_step",
    "nightmare_watcher", "nightmare_hound", "nightmare_wardened",
    "nightmare_false_survivor", "nightmare_unbound",
)
CREATURE_IDS = (
    "null fear death almighty null_apostle cave_jar stalker observer hunter burrower mimic "
    "stillborn_statue agitated_one lurker howler dredge pilgrim ceiling_dweller colossus "
    "nightmare_watcher nightmare_hound nightmare_wardened nightmare_false_survivor nightmare_unbound"
).split()
CREATURE_LAYERS = ("ambient", "move", "attack", "hurt", "death", "secondary")
ANIMATION_ACTIONS = ("idle", "walk", "sprint", "attack", "death", "alert")

if len(JARS) != 1:
    raise SystemExit(f"Expected one distributable JAR, found {len(JARS)}: {JARS}")

with ZipFile(JARS[0]) as jar:
    names = set(jar.namelist())
    missing_textures = [name for name in TEXTURES
                        if f"assets/theoutlands/textures/entity/{name}.png" not in names]
    missing_textures.extend(
        f"nightmare/{name}" for name in NIGHTMARE_TEXTURES
        if f"assets/theoutlands/textures/entity/nightmare/{name}.png" not in names
    )
    missing_sounds = [name for name in SOUNDS
                      if f"assets/theoutlands/sounds/{name}.ogg" not in names]
    missing_models = []
    anatomy_counts = {}
    for entity in CREATURE_IDS:
        model_path = f"assets/theoutlands/geo/entity/{entity}.geo.json"
        if model_path not in names:
            missing_models.append(entity)
            continue
        model = json.loads(jar.read(model_path))["minecraft:geometry"][0]
        bone_names = {bone["name"] for bone in model["bones"]}
        anatomy = {name for name in bone_names if name.startswith("anatomy_" + entity + "_")}
        anatomy_counts[entity] = len(anatomy)
        if len(anatomy) < 14 or len(bone_names) != len(model["bones"]):
            missing_models.append(entity + " (anatomy or duplicate-bone check)")
        parents = {bone["name"]: bone.get("parent") for bone in model["bones"]}
        if any(parent is not None and parent not in parents for parent in parents.values()):
            missing_models.append(entity + " (invalid bone parent)")
    animation_path = "assets/theoutlands/animations/entity/outlands_monster.animation.json"
    missing_animations = []
    if animation_path not in names:
        missing_animations.append("outlands_monster.animation.json")
    else:
        animations = json.loads(jar.read(animation_path))["animations"]
        for entity in CREATURE_IDS:
            anatomy = {name for name in (f"anatomy_{entity}_{suffix}" for suffix in ())}
            model_path = f"assets/theoutlands/geo/entity/{entity}.geo.json"
            if model_path in names:
                model = json.loads(jar.read(model_path))["minecraft:geometry"][0]
                anatomy = {bone["name"] for bone in model["bones"]
                           if bone["name"].startswith("anatomy_" + entity + "_")}
            for action in ANIMATION_ACTIONS:
                clip_name = f"animation.outlands.{action}_{entity}"
                clip = animations.get(clip_name)
                if clip is None or not anatomy.issubset(set(clip.get("bones", {}))):
                    missing_animations.append(clip_name)
        if len(animations) < len(CREATURE_IDS) * len(ANIMATION_ACTIONS) + 27:
            missing_animations.append("incomplete animation library")
    missing_creature_layers = []
    if "assets/theoutlands/sounds.json" not in names:
        missing_sounds.append("sounds.json")
    else:
        definitions = json.loads(jar.read("assets/theoutlands/sounds.json"))
        for entity in CREATURE_IDS:
            for layer in CREATURE_LAYERS:
                event = f"creature_{layer}_{entity}"
                definition = definitions.get(event)
                if not definition:
                    missing_creature_layers.append(event)
                    continue
                for sound in definition.get("sounds", []):
                    sound_name = sound.get("name", "").split(":", 1)[-1]
                    sound_path = f"assets/theoutlands/sounds/{sound_name}.ogg"
                    if sound_path not in names:
                        missing_creature_layers.append(event + " -> " + sound_name)
    invalid_textures = []
    texture_hashes = set()
    for entity in TEXTURES + [f"nightmare/{name}" for name in NIGHTMARE_TEXTURES]:
        texture_path = f"assets/theoutlands/textures/entity/{entity}.png"
        if texture_path not in names:
            continue
        content = jar.read(texture_path)
        if len(content) < 24 or content[:8] != b"\\x89PNG\\r\\n\\x1a\\n":
            invalid_textures.append(entity + " (invalid PNG)")
            continue
        width, height = struct.unpack(">II", content[16:24])
        expected = (128, 128) if entity == "colossus" else (64, 128) if entity == "pilgrim" else (64, 64)
        if (width, height) != expected:
            invalid_textures.append(entity + f" ({width}x{height})")
        texture_hashes.add(hash(content))
    if len(texture_hashes) != len(TEXTURES) + len(NIGHTMARE_TEXTURES):
        invalid_textures.append("duplicate or missing texture outputs")
    if missing_textures or missing_sounds or missing_models or missing_animations or missing_creature_layers or invalid_textures:
        if missing_textures:
            print("Missing packaged textures:", ", ".join(missing_textures), file=sys.stderr)
        if missing_sounds:
            print("Missing packaged audio:", ", ".join(missing_sounds), file=sys.stderr)
        if missing_models:
            print("Missing or invalid packaged geometry:", ", ".join(missing_models), file=sys.stderr)
        if missing_animations:
            print("Missing or incomplete packaged animations:", ", ".join(missing_animations), file=sys.stderr)
        if missing_creature_layers:
            print("Missing creature sound layers:", ", ".join(missing_creature_layers), file=sys.stderr)
        if invalid_textures:
            print("Invalid packaged textures:", ", ".join(invalid_textures), file=sys.stderr)
        raise SystemExit(1)

print(f"Packaged asset audit passed: {len(TEXTURES) + len(NIGHTMARE_TEXTURES)} distinct textures, "
      f"{len(CREATURE_IDS)} creature rigs, {len(CREATURE_IDS) * len(ANIMATION_ACTIONS)} creature animations, "
      f"{len(CREATURE_IDS) * len(CREATURE_LAYERS)} creature audio layers and {len(SOUNDS)} dedicated entity sounds "
      f"are present in {JARS[0].name}.")
