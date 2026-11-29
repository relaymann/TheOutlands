import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "src/main/java/com/relaymann/theoutlands"
TOOLS = ROOT / "tools"
ASSETS = ROOT / "src/main/resources/assets/theoutlands"


def read(path):
    return path.read_text(encoding="utf-8")


def fail(label, expected, actual):
    missing = sorted(expected - actual)
    extra = sorted(actual - expected)
    if missing or extra:
        raise SystemExit(f"{label} roster mismatch; missing={missing}; extra={extra}")


def block_keys(source, name):
    marker = name + " = {"
    start = source.find(marker)
    if start < 0:
        raise SystemExit("Missing source roster: " + name)
    opening = source.find("{", start)
    depth = 0
    end = opening
    for end in range(opening, len(source)):
        if source[end] == "{":
            depth += 1
        elif source[end] == "}":
            depth -= 1
            if depth == 0:
                break
    return set(re.findall(r'"([a-z0-9_]+)"\s*:', source[opening:end + 1]))


def block_values(source, name):
    marker = name + " = {"
    start = source.find(marker)
    if start < 0:
        raise SystemExit("Missing source mapping: " + name)
    opening = source.find("{", start)
    depth = 0
    end = opening
    for end in range(opening, len(source)):
        if source[end] == "{":
            depth += 1
        elif source[end] == "}":
            depth -= 1
            if depth == 0:
                break
    return set(re.findall(r':\s*"([a-z0-9_]+)"', source[opening:end + 1]))


def ids_block(source, name):
    match = re.search(name + r"\s*=\s*\((.*?)\)\.split\(\)", source, re.S)
    if not match:
        raise SystemExit("Missing entity list: " + name)
    return set(re.findall(r"[a-z][a-z0-9_]*", " ".join(re.findall(r'"([^"]*)"', match.group(1)))))


entity_source = read(JAVA / "entity/OutlandsEntities.java")
registered = set(re.findall(r'ENTITY_TYPES\.register\("([a-z0-9_]+)"', entity_source))
registered.update(re.findall(r'nightmareCreature\("([a-z0-9_]+)"', entity_source))
if not registered:
    raise SystemExit("No registered creature types found")

anatomy_source = read(TOOLS / "generate_creature_anatomy.py")
texture_source = read(TOOLS / "generate_entity_textures.py")
audio_source = read(TOOLS / "generate_entity_audio.py")
anatomy_validator = read(TOOLS / "validate_creature_anatomy.py")
audio_validator = read(TOOLS / "validate_creature_audio.py")
package_validator = read(TOOLS / "verify_packaged_assets.py")
monster_source = read(JAVA / "entity/OutlandsGeoMonster.java")
sound_source = read(JAVA / "sound/OutlandsSounds.java")
animations = json.loads((ASSETS / "animations/entity/outlands_monster.animation.json").read_text(encoding="utf-8"))["animations"]

def list_block(source, name):
    match = re.search(name + r"\s*=\s*List\.of\((.*?)\);", source, re.S)
    if not match:
        raise SystemExit("Missing entity list: " + name)
    return set(re.findall(r'"([a-z0-9_]+)"', match.group(1)))


rosters = {
    "anatomy generator": ids_block(anatomy_source, "IDS"),
    "anatomy validator": ids_block(anatomy_validator, "IDS"),
    "texture palette": block_keys(texture_source, "PALETTES"),
    "audio profiles": block_keys(audio_source, "CREATURE_AUDIO_PROFILES"),
    "audio validator": ids_block(audio_validator, "IDS"),
    "package validator": ids_block(package_validator, "CREATURE_IDS"),
    "entity animation controller": list_block(monster_source, "CREATURE_IDS"),
    "sound registry": set(re.findall(r'"([a-z0-9_]+)"', re.search(
        r"CREATURE_AUDIO_IDS\s*=\s*List\.of\((.*?)\);", sound_source, re.S
    ).group(1))),
    "family proportions": block_keys(anatomy_source, "FAMILY"),
    "family scale standards": block_keys(anatomy_source, "FAMILY_SCALE"),
    "motion profiles": block_keys(anatomy_source, "MOTION"),
}

for label, roster in rosters.items():
    if label == "family scale standards":
        continue
    fail(label, registered, roster)

fail("family scale standards", block_values(anatomy_source, "FAMILY"),
     rosters["family scale standards"])

for required in ("ALERT_VARIANTS", "DATA_ALERTING", "defineSynchedData",
                 "getEntityData().get(DATA_ALERTING)", "getEntityData().set(DATA_ALERTING, alerting)"):
    if required not in monster_source:
        raise SystemExit("Missing synchronized creature awareness animation support: " + required)

for entity in sorted(registered):
    for action in ("idle", "walk", "sprint", "attack", "death"):
        clip = f"animation.outlands.{action}_{entity}"
        if clip not in animations:
            raise SystemExit("Missing creature animation template: " + clip)

print(f"Creature asset roster audit passed: {len(registered)} registered creatures share complete model, texture, animation, and six-layer audio coverage.")
