#!/usr/bin/env python3
import json
import re
import struct
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/theoutlands"
IDS = ("null fear death almighty null_apostle cave_jar stalker observer hunter burrower mimic "
       "stillborn_statue agitated_one lurker howler dredge pilgrim ceiling_dweller colossus "
       "nightmare_watcher nightmare_hound nightmare_wardened nightmare_false_survivor nightmare_unbound").split()
LAYERS = ("ambient", "move", "attack", "hurt", "death", "secondary")
ACTIONS = ("idle", "walk", "sprint", "attack", "death")


def registered_ids(source, name):
    match = re.search(name + r"\s*=\s*List\.of\((.*?)\);", source, re.S)
    if not match:
        raise SystemExit("Missing creature registry: " + name)
    return re.findall(r'"([^"]+)"', match.group(1))


def texture_path(entity):
    if entity.startswith("nightmare_"):
        return ASSETS / "textures/entity/nightmare" / (entity.removeprefix("nightmare_") + ".png")
    return ASSETS / "textures/entity" / (entity + ".png")


def main():
    entity_source = (ROOT / "src/main/java/com/relaymann/theoutlands/entity/OutlandsGeoMonster.java").read_text(encoding="utf-8")
    sound_source = (ROOT / "src/main/java/com/relaymann/theoutlands/sound/OutlandsSounds.java").read_text(encoding="utf-8")
    if registered_ids(entity_source, "CREATURE_IDS") != IDS:
        raise SystemExit("Entity renderer registry does not match the creature roster")
    if registered_ids(sound_source, "CREATURE_AUDIO_IDS") != IDS:
        raise SystemExit("Creature audio registry does not match the creature roster")
    if "DATA_ALERTING" not in entity_source or "ALERT_VARIANTS" not in entity_source or "defineSynchedData" not in entity_source:
        raise SystemExit("Synchronized creature alert animation support is incomplete")
    anatomy_generator = (ROOT / "tools/generate_creature_anatomy.py").read_text(encoding="utf-8")
    if "alert_name" not in anatomy_generator or 'anim[alert_name]["loop"]=True' not in anatomy_generator:
        raise SystemExit("Creature alert animation generation is incomplete")
    animations = json.loads((ASSETS / "animations/entity/outlands_monster.animation.json").read_text(encoding="utf-8"))["animations"]
    sounds = json.loads((ASSETS / "sounds.json").read_text(encoding="utf-8"))
    for entity in IDS:
        geometry_path = ASSETS / "geo/entity" / (entity + ".geo.json")
        if not geometry_path.is_file():
            raise SystemExit("Missing source geometry: " + entity)
        geometry_data = json.loads(geometry_path.read_text(encoding="utf-8"))
        rig = geometry_data["minecraft:geometry"][0]
        texture = texture_path(entity)
        if not texture.is_file():
            raise SystemExit("Missing source texture: " + entity)
        image = texture.read_bytes()
        if len(image) < 24 or image[:8] != b"\x89PNG\r\n\x1a\n":
            raise SystemExit("Invalid source texture: " + entity)
        dimensions = struct.unpack(">II", image[16:24])
        expected = (rig["description"]["texture_width"], rig["description"]["texture_height"])
        if dimensions != expected:
            raise SystemExit("Source texture dimensions mismatch: " + entity)
        bone_names = {bone["name"] for bone in rig["bones"]}
        if not {"root", "body", "head", "left_arm", "right_arm", "left_leg", "right_leg"}.issubset(bone_names):
            raise SystemExit("Incomplete base rig: " + entity)
        for action in ACTIONS:
            name = "animation.outlands." + action + "_" + entity
            clip = animations.get(name)
            if not clip or float(clip.get("animation_length", 0)) <= 0 or not clip.get("bones"):
                raise SystemExit("Missing or empty creature animation: " + name)
        for layer in LAYERS:
            event = "creature_" + layer + "_" + entity
            definition = sounds.get(event)
            if not definition or not definition.get("sounds"):
                raise SystemExit("Missing creature sound event: " + event)
    for layer, method in (
        ("ambient", "creatureAmbient"),
        ("move", "creatureMove"),
        ("attack", "creatureAttack"),
        ("hurt", "creatureHurt"),
        ("death", "creatureDeath"),
        ("secondary", "creatureSecondary")
    ):
        if "registerCreatureLayer(\"" + layer + "\")" not in sound_source:
            raise SystemExit("Missing sound registration layer: " + layer)
        if "OutlandsSounds." + method + "(creatureId())" not in entity_source:
            raise SystemExit("Missing runtime sound hook: " + method)
    print("Creature asset roster passed: 24 source rigs, 24 matched textures, 120 creature clips, and 144 sound events.")


if __name__ == "__main__":
    main()
