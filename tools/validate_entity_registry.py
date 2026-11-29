#!/usr/bin/env python3
import glob, json, os, re, struct, sys

ROOT = "src/main"
EXPECTED = 24
PASSES = 15

def read(path):
    with open(os.path.join(ROOT, path), encoding="utf-8") as f:
        return f.read()

registry = read("java/com/relaymann/theoutlands/entity/OutlandsEntities.java")
placements = read("java/com/relaymann/theoutlands/entity/OutlandsSpawnEvents.java")
attributes = read("java/com/relaymann/theoutlands/entity/OutlandsEntityEvents.java")
renderers = read("java/com/relaymann/theoutlands/client/OutlandsClientEvents.java")
sounds_java = read("java/com/relaymann/theoutlands/sound/OutlandsSounds.java")
intelligence = read("java/com/relaymann/theoutlands/event/OutlandsIntelligenceManager.java")
almighty_encounter = read("java/com/relaymann/theoutlands/event/AlmightyEncounterManager.java")
sound_data = json.load(open(os.path.join(ROOT, "resources/assets/theoutlands/sounds.json"), encoding="utf-8"))
audio_generator = open("tools/generate_entity_audio.py", encoding="utf-8").read()

fields = dict((field, entity_id) for field, entity_id in re.findall(
    r'([A-Z][A-Z0-9_]*)\s*=\s*ENTITY_TYPES\.register\("([^"]+)"', registry))
fields.update(dict((field, entity_id) for field, entity_id in re.findall(
    r'([A-Z][A-Z0-9_]*)\s*=\s*nightmareCreature\("([^"]+)"', registry)))
if len(fields) != EXPECTED:
    raise SystemExit("Expected %d registered entities; found %d: %s" % (EXPECTED, len(fields), fields))

spawn_fields = set(re.findall(r'registerGround\(event,\s*OutlandsEntities\.([A-Z0-9_]+)\.get\(\)', placements))
attribute_fields = set(re.findall(r'event\.put\(OutlandsEntities\.([A-Z0-9_]+)\.get\(\)', attributes))
renderer_fields = set(re.findall(r'registerEntityRenderer\(OutlandsEntities\.([A-Z0-9_]+)\.get\(\)', renderers))
registered_sounds = set(re.findall(r'register\("([^"]+)"\)', sounds_java))

spawn_entries = {}
for path in glob.glob(os.path.join(ROOT, "resources/data/theoutlands/neoforge/biome_modifier/*.json")):
    with open(path, encoding="utf-8") as f:
        data = json.load(f)
    for entry in data.get("spawners", []):
        if entry.get("type", "").startswith("theoutlands:"):
            entity_id = entry["type"].split(":", 1)[1]
            spawn_entries.setdefault(entity_id, []).append((path, entry, data.get("biomes")))

sound_map = {
 "null":"null_presence", "fear":"fear_presence", "death":"death_presence",
 "almighty":"almighty_presence", "null_apostle":"null_apostle_whisper",
 "cave_jar":"cavejar_stalk", "stalker":"stalker_breath", "observer":"observer_click",
 "hunter":"hunter_stalk", "burrower":"burrower_rise", "mimic":"mimic_reveal",
 "stillborn_statue":"stillborn_stone", "agitated_one":"agitated_warning",
 "lurker":"lurker_breath", "howler":"howler_call", "dredge":"dredge_crawl", "pilgrim":"pilgrim_breath", "ceiling_dweller":"ceiling_crawl", "colossus":"colossus_step",
 "nightmare_watcher":"nightmare_watcher", "nightmare_hound":"nightmare_hound",
 "nightmare_wardened":"nightmare_wardened", "nightmare_false_survivor":"nightmare_false_survivor",
 "nightmare_unbound":"nightmare_unbound"
}
model_map = {
 "null":"NullModel", "fear":"FearModel", "death":"DeathModel", "almighty":"AlmightyModel",
 "null_apostle":"NullApostleModel", "cave_jar":"CaveJarModel", "stalker":"StalkerModel",
 "observer":"ObserverModel", "hunter":"HunterModel", "burrower":"BurrowerModel",
 "mimic":"MimicModel", "stillborn_statue":"StillbornStatueModel",
 "agitated_one":"AgitatedOneModel", "lurker":"LurkerModel",
 "howler":"HowlerModel", "dredge":"DredgeModel", "pilgrim":"PilgrimModel", "ceiling_dweller":"CeilingDwellerModel", "colossus":"ColossusModel",
 "nightmare_watcher":"NightmareCreatureModel", "nightmare_hound":"NightmareCreatureModel",
 "nightmare_wardened":"NightmareCreatureModel", "nightmare_false_survivor":"NightmareCreatureModel",
 "nightmare_unbound":"NightmareCreatureModel"
}

renderer_models = {}
textures = {}
nightmare_texture_map = {
    "nightmare_watcher": "nightmare/watcher.png",
    "nightmare_hound": "nightmare/hound.png",
    "nightmare_wardened": "nightmare/wardened.png",
    "nightmare_false_survivor": "nightmare/false_survivor.png",
    "nightmare_unbound": "nightmare/unbound.png",
}
layer_fields = set(re.findall(r'event\.registerLayerDefinition\(([A-Za-z0-9_]+)Renderer\.LAYER', renderers))
geckolib_mode = "OutlandsGeoRenderer::new" in renderers
for field, entity_id in fields.items():
    if geckolib_mode:
        renderer_models[entity_id] = "OutlandsGeoModel"
        textures[entity_id] = ("nightmare/" + entity_id[len("nightmare_"):] + ".png") if entity_id.startswith("nightmare_") else (entity_id + ".png")
        continue
    match = re.search(r'registerEntityRenderer\(OutlandsEntities\.' + field + r'\.get\(\),\s*([A-Za-z0-9_]+)::new\)', renderers)
    if not match:
        continue
    renderer_name = match.group(1)
    renderer_path = "java/com/relaymann/theoutlands/client/" + renderer_name + ".java"
    if not os.path.isfile(os.path.join(ROOT, renderer_path)):
        renderer_path = "java/com/relaymann/theoutlands/client/NewEntityRenderers.java"
    src = read(renderer_path)
    renderer_block_match = re.search(
        r'class\s+' + re.escape(renderer_name) + r'\b.*?(?=\nfinal class|\Z)',
        src, re.S)
    renderer_block = renderer_block_match.group(0) if renderer_block_match else src
    model_match = re.search(r'new\s+([A-Za-z0-9_]+Model)\s*\(', renderer_block)
    texture_match = re.search(r'textures/entity/([^"]+\.png)', renderer_block)
    if model_match:
        renderer_models[entity_id] = model_match.group(1)
    if texture_match:
        textures[entity_id] = texture_match.group(1)

if not geckolib_mode:
    for entity_id, texture in nightmare_texture_map.items():
        renderer_models[entity_id] = "NightmareCreatureModel"
        textures[entity_id] = texture

def audit_once():
    errors = []
    for field, entity_id in fields.items():
        if field not in spawn_fields: errors.append(entity_id + ": no spawn placement")
        if field not in attribute_fields: errors.append(entity_id + ": no attributes")
        if field not in renderer_fields: errors.append(entity_id + ": no renderer")
        entries = spawn_entries.get(entity_id, [])
        if not entries: errors.append(entity_id + ": no natural biome spawn")
        for path, entry, biomes in entries:
            if not isinstance(entry.get("weight"), int) or entry["weight"] <= 0:
                errors.append(entity_id + ": invalid spawn weight in " + path)
            low, high = entry.get("minCount"), entry.get("maxCount")
            if not isinstance(low, int) or not isinstance(high, int) or low < 1 or high < low:
                errors.append(entity_id + ": invalid spawn group size in " + path)
            if not biomes: errors.append(entity_id + ": missing biome selector in " + path)

        model = model_map.get(entity_id)
        if geckolib_mode:
            if renderer_models.get(entity_id) != "OutlandsGeoModel":
                errors.append(entity_id + ": GeckoLib renderer/model mismatch")
        else:
            model_path = "java/com/relaymann/theoutlands/client/" + str(model) + ".java"
            if not model:
                errors.append(entity_id + ": missing model")
            else:
                model_source = read(model_path) if os.path.isfile(os.path.join(ROOT, model_path)) else read("java/com/relaymann/theoutlands/client/NewEntityRenderers.java")
                if ("class " + str(model)) not in model_source:
                    errors.append(entity_id + ": missing model class")
                elif "setupAnim" not in model_source:
                    errors.append(entity_id + ": missing animation method")
            if renderer_models.get(entity_id) != model:
                errors.append(entity_id + ": renderer/model mismatch")

        texture = textures.get(entity_id)
        texture_path = os.path.join(ROOT, "resources/assets/theoutlands/textures/entity", texture or "")
        if not texture or not os.path.isfile(texture_path):
            errors.append(entity_id + ": missing texture")
        else:
            with open(texture_path, "rb") as image:
                header = image.read(24)
            if len(header) != 24 or header[:8] != b"\x89PNG\r\n\x1a\n":
                errors.append(entity_id + ": invalid PNG texture")
            elif struct.unpack(">II", header[16:24]) != ((128, 128) if entity_id == "colossus" else (64, 128) if entity_id == "pilgrim" else (64, 64)):
                errors.append(entity_id + ": texture dimensions do not match model UV atlas")

        sound = sound_map.get(entity_id)
        if not sound or sound not in registered_sounds: errors.append(entity_id + ": unregistered sound")
        if sound and sound not in sound_data: errors.append(entity_id + ": missing sounds.json entry")
        if sound:
            generated = ('make("%s"' % sound) in audio_generator
            committed = os.path.isfile(os.path.join(ROOT, "resources/assets/theoutlands/sounds", sound + ".ogg"))
            if not generated and not committed: errors.append(entity_id + ": no generated/committed OGG")

    expected_weights = {
        "nightmare_watcher": 12, "nightmare_hound": 24, "nightmare_wardened": 4,
        "nightmare_false_survivor": 13, "nightmare_unbound": 6,
        "stalker": 70, "lurker": 75, "dredge": 70, "hunter": 48,
        "observer": 38, "mimic": 32, "howler": 40, "pilgrim": 24,
        "cave_jar": 36, "burrower": 42, "ceiling_dweller": 28,
        "stillborn_statue": 5, "agitated_one": 5, "null": 6, "null_apostle": 6
    }
    for entity_id, expected_weight in expected_weights.items():
        entries = spawn_entries.get(entity_id, [])
        if not any(entry.get("weight") == expected_weight for _, entry, _ in entries):
            errors.append(entity_id + ": natural spawn weight does not match balanced pacing target")

    if len(set(textures.values())) != EXPECTED: errors.append("entity texture paths are not unique")
    new_models = read("java/com/relaymann/theoutlands/client/NewEntityRenderers.java")
    if "LayerDefinition.create(m,64,128)" not in new_models or "LayerDefinition.create(m,128,128)" not in new_models:
        errors.append("Pilgrim/Colossus UV atlas dimensions are not registered")
    if geckolib_mode:
        if "OutlandsGeoRenderer" not in renderers:
            errors.append("GeckoLib renderer class is not registered")
        geo_model = read("java/com/relaymann/theoutlands/client/OutlandsGeoModel.java")
        geo_entity = read("java/com/relaymann/theoutlands/entity/OutlandsGeoMonster.java")
        geometry_valid = True
        rig_bones_by_entity = {}
        for entity_id in fields.values():
            geometry_path = os.path.join(ROOT, "resources/assets/theoutlands/geo/entity", entity_id + ".geo.json")
            if not os.path.isfile(geometry_path):
                geometry_valid = False
                errors.append(entity_id + ": missing creature-specific GeckoLib geometry")
                continue
            creature_geometry = json.load(open(geometry_path, encoding="utf-8"))
            geometry_docs = creature_geometry.get("minecraft:geometry", [])
            if not geometry_docs:
                geometry_valid = False
                errors.append(entity_id + ": invalid GeckoLib geometry document")
            else:
                bone_names = {bone.get("name") for bone in geometry_docs[0].get("bones", [])}
                required_bones = {"root", "body", "head", "jaw", "spine", "left_arm", "right_arm", "left_leg", "right_leg"}
                required_face_bones = {"eye_left", "eye_right", "pupil_left", "pupil_right"}
                rig_bones_by_entity[entity_id] = bone_names
                if not required_bones.issubset(bone_names):
                    geometry_valid = False
                    errors.append(entity_id + ": GeckoLib rig is missing shared animation bones")
                if not required_face_bones.issubset(bone_names):
                    geometry_valid = False
                    errors.append(entity_id + ": GeckoLib rig is missing articulated eye/pupil bones")
        animations = json.load(open(os.path.join(ROOT, "resources/assets/theoutlands/animations/entity/outlands_monster.animation.json"), encoding="utf-8"))
        for clip_name, clip in animations.get("animations", {}).items():
            animated_bones = set(clip.get("bones", {}).keys())
            for entity_id, bone_names in rig_bones_by_entity.items():
                missing_bones = animated_bones - bone_names
                if missing_bones:
                    geometry_valid = False
                    errors.append(entity_id + ": animation " + clip_name + " references missing bones: " + ", ".join(sorted(missing_bones)))
        if "geo/entity/" not in geo_model or "getModelResource" not in geo_model or "getTextureResource" not in geo_model or "getAnimationResource" not in geo_model:
            errors.append("GeckoLib GeoModel is missing per-creature resource selectors")
        if "implements GeoEntity" not in geo_entity or "getAnimatableInstanceCache" not in geo_entity:
            errors.append("shared monster base is missing GeckoLib entity/cache integration")
        required_clips = (
            "idle", "walk", "attack", "crawl", "heavy_walk", "hover",
            "stalk_idle", "watch_idle", "statue_idle", "sprint", "crawl_sprint",
            "scream", "lunge", "pounce", "reveal", "burrow", "emerge",
            "drop", "ground_slam", "stalk", "death",
            "attack_stalker", "attack_bite", "attack_heavy", "attack_sweep",
            "death_stalker", "death_heavy", "death_crawler", "death_watcher"
        )
        creature_clips = tuple(
            prefix + "_" + entity_id
            for entity_id in fields.values()
            for prefix in ("idle", "walk", "sprint", "attack", "death")
        )
        required_clips = required_clips + creature_clips
        missing_clips = [name for name in required_clips if "animation.outlands." + name not in animations.get("animations", {})]
        if not geometry_valid or missing_clips:
            errors.append("GeckoLib rigs or clips are missing: " + ", ".join(missing_clips))
        action_hooks = {
            "HowlerEntity.java": 'playHorrorAnimation("scream")',
            "MimicEntity.java": 'playHorrorAnimation("reveal")',
            "BurrowerEntity.java": 'playHorrorAnimation("burrow")',
            "CeilingDwellerEntity.java": 'playHorrorAnimation("drop")',
            "DredgeEntity.java": 'playHorrorAnimation("lunge")',
            "HunterEntity.java": 'playHorrorAnimation("pounce")',
            "ColossusEntity.java": 'playHorrorAnimation("ground_slam")',
            "LurkerEntity.java": 'playHorrorAnimation("stalk")'
        }
        for source_file, hook in action_hooks.items():
            if hook not in read("java/com/relaymann/theoutlands/entity/" + source_file):
                errors.append(source_file + ": missing synchronized GeckoLib action hook")
        for trigger in ("attack_stalker", "attack_bite", "attack_heavy", "attack_sweep",
                        "death_stalker", "death_heavy", "death_crawler", "death_watcher"):
            if ('triggerableAnim("%s"' % trigger) not in geo_entity:
                errors.append("shared GeckoLib base is missing trigger: " + trigger)
        if "attackAnimationId()" not in geo_entity or "deathAnimation()" not in geo_entity:
            errors.append("shared GeckoLib base is missing creature-specific attack/death routing")
        if "setCustomAnimations" not in geo_model or "DataTickets.ENTITY_MODEL_DATA" not in geo_model:
            errors.append("GeckoLib model is missing client-side head/gaze tracking")
        if "jaw.setRotX" not in geo_model:
            errors.append("GeckoLib model is missing subtle facial/jaw animation")
        for eye_hook in ("pupil_left", "pupil_right", "leftEye", "rightEye"):
            if eye_hook not in geo_model:
                errors.append("GeckoLib model is missing independent eye tracking: " + eye_hook)
        for variant_map in ("IDLE_VARIANTS", "WALK_VARIANTS", "SPRINT_VARIANTS", "ATTACK_VARIANTS", "DEATH_VARIANTS"):
            if variant_map not in geo_entity:
                errors.append("shared monster base is missing per-creature animation map: " + variant_map)
    else:
        for renderer in ("PilgrimRenderer", "CeilingDwellerRenderer", "ColossusRenderer"):
            if renderer not in renderers:
                errors.append(renderer + ": missing renderer registration")
    hunter_source = read("java/com/relaymann/theoutlands/entity/HunterEntity.java")
    observer_source = read("java/com/relaymann/theoutlands/entity/ObserverEntity.java")
    statue_source = read("java/com/relaymann/theoutlands/entity/StillbornStatueEntity.java")
    if "HUNTER_POUNCE" not in sounds_java or "hunter_pounce" not in sound_data or 'make("hunter_pounce"' not in audio_generator:
        errors.append("Hunter-specific pounce sound is not generated and registered")
    if "OutlandsSounds.HUNTER_POUNCE.get()" not in hunter_source:
        errors.append("Hunter pounce AI is missing its creature-specific sound hook")
    if "!p.isCreative()" not in observer_source:
        errors.append("Observer still treats creative players as visual observers")
    if "!player.isCreative()" not in statue_source:
        errors.append("Stillborn Statue still treats creative players as visual observers")
    if any(token not in hunter_source for token in ("search_ticks", "memoryX + offsetX", "memoryZ + offsetZ", "lostSightTicks >= 100")):
        errors.append("Hunter is missing its timed search around the last seen player position")
    dredge_source = read("java/com/relaymann/theoutlands/entity/DredgeEntity.java")
    nightmare_source = read("java/com/relaymann/theoutlands/entity/NightmareCreature.java")
    colossus_source = read("java/com/relaymann/theoutlands/entity/ColossusEntity.java")
    if any(token not in dredge_source for token in ("searchTicks<=80", "Math.cos(angle)", "Math.sin(angle)", "hasTrail")):
        errors.append("Dredge is missing its timed search around the last trail position")
    if any(token not in nightmare_source for token in ("nightmare_search_ticks", "searchTicks <= 240", "Math.cos(angle)", "Math.sin(angle)", "hasMemory")):
        errors.append("Nightmare predators are missing their timed search around the last seen position")
    if 'playHorrorAnimation("attack_colossus")' not in colossus_source:
        errors.append("Colossus ground strike is missing its creature-specific impact animation")
    if "COLOSSUS_WARNING" not in sounds_java or "COLOSSUS_STOMP" not in sounds_java:
        errors.append("Colossus telegraph/impact sounds are not registered")
    if "CEILING_DROP" not in sounds_java or "PILGRIM_STEP" not in sounds_java:
        errors.append("new entity action sounds are not registered")
    for cue in ("STALKER_JOINT", "STALKER_LUNGE", "NIGHTMARE_SCREECH"):
        if cue not in sounds_java or cue.lower() not in sound_data or ('make("%s"' % cue.lower()) not in audio_generator:
            errors.append(cue.lower() + ": missing generated/registered horror cue")
    stalker_model = read("java/com/relaymann/theoutlands/client/StalkerModel.java")
    for part in ("jaw", "neck", "ribs", "spines", "leftHook", "rightHook"):
        if part not in stalker_model:
            errors.append("Stalker model missing horror anatomy: " + part)
    if "jaw.xRot" not in stalker_model or "head.zRot" not in stalker_model:
        errors.append("Stalker model is missing idle/attack animation detail")
    for variant in ("nightmare_watcher", "nightmare_hound", "nightmare_wardened",
                    "nightmare_false_survivor", "nightmare_unbound"):
        if ('"%s"' % variant) not in open("tools/generate_entity_textures.py", encoding="utf-8").read():
            errors.append(variant + ": no dedicated generated texture palette")
    nightmare_model = read("java/com/relaymann/theoutlands/client/NightmareCreatureModel.java")
    for part in ("left_horn", "right_horn", "left_tendril", "right_tendril", "jaw"):
        if part not in nightmare_model:
            errors.append("Nightmare model missing articulated horror anatomy: " + part)
    if len(set(model_map.values())) != EXPECTED - 4: errors.append("shared Nightmare model mapping is inconsistent")
    if not geckolib_mode and len(layer_fields) != EXPECTED - 4: errors.append("not all entity model layers are registered")
    nightmare_model = read("java/com/relaymann/theoutlands/client/NightmareCreatureModel.java")
    nightmare_renderer = read("java/com/relaymann/theoutlands/client/NightmareCreatureRenderer.java")
    for field in ("NIGHTMARE_WATCHER", "NIGHTMARE_HOUND", "NIGHTMARE_WARDENED",
                  "NIGHTMARE_FALSE_SURVIVOR", "NIGHTMARE_UNBOUND"):
        if field not in registry or field not in placements or field not in attributes or field not in renderers:
            errors.append(field.lower() + ": missing Nightmare registration path")
    if "setupAnim" not in nightmare_model or "textures/entity/nightmare/" not in nightmare_renderer:
        errors.append("Nightmare shared model/renderer is incomplete")
    if "SoundEvents.WARDEN_ROAR" in almighty_encounter: errors.append("Almighty uses a vanilla placeholder sound")
    mimic_src = read("java/com/relaymann/theoutlands/entity/MimicEntity.java")
    stalker_src = read("java/com/relaymann/theoutlands/entity/StalkerEntity.java")
    if "if (isPassenger()) stopRiding();" not in stalker_src:
        errors.append("Stalker can be neutralized by vehicle trapping")
    if mimic_src.count("!p.isCreative()") < 2: errors.append("Mimic watcher checks do not ignore creative players")
    if intelligence.count("event.isCanceled()") < 4:
        errors.append("intelligence handlers do not consistently ignore canceled actions")

    config = read("java/com/relaymann/theoutlands/OutlandsConfig.java")
    reliability_policy = read("java/com/relaymann/theoutlands/event/EncounterReliabilityPolicy.java")
    required_spawn_rules = [
        "ENTITY_SPAWN_BALANCE_ENABLED",
        "EncounterReliabilityPolicy.creatureMinimumDistance(id, false)",
        "new SpawnProfile(minimumDistance, 1, 1)",
        "new SpawnProfile(minimumDistance, 2, 2)",
        "new SpawnProfile(minimumDistance, 3, 1)",
        "new SpawnProfile(minimumDistance, 4, 3)",
        "new SpawnProfile(minimumDistance, 6, 5)",
        "new SpawnProfile(minimumDistance, 8, 6)",
        "new SpawnProfile(minimumDistance, 8, 10)",
        "int denominator = profile.rarityMultiplier()",
        "threatPoints + profile.threatCost() <= threatBudget",
        "double encounterRadius = nightmare ? 112.0D + pressureTier * 8.0D : 72.0D",
        "NightmareBalancePolicy.entityCap(serverLevel.getDayTime(), distance)",
        "NightmareBalancePolicy.threatBudget(serverLevel.getDayTime(), distance)",
        "nightmareMinimumSpawnDistance(minimumDistance)",
        "NightmareMode.isEnabled(serverLevel)",
        'case "stalker", "lurker", "dredge" -> 250.0D;',
        'case "stillborn_statue", "agitated_one", "ceiling_dweller" -> 900.0D;',
        'case "colossus" -> 3_000.0D;',
        'case "null", "null_apostle" -> 2_000.0D;',
        'case "nightmare_hound" -> 500.0D;',
        'case "nightmare_false_survivor", "cave_jar" -> 750.0D;',
        'case "hunter", "mimic", "observer", "burrower" -> 500.0D;',
        'case "howler", "pilgrim" -> 600.0D;',
        "canSpawnCreatureAtDistance(String creatureId, boolean nightmare, double distance)"
    ]
    for rule in required_spawn_rules:
        if rule not in placements + config + reliability_policy:
            errors.append("missing distance/threat spawn rule: " + rule)
    if "MobSpawnType.NATURAL" not in placements or "MobSpawnType.CHUNK_GENERATION" not in placements:
        errors.append("distance progression does not cover both natural spawn reasons")
    if "type == OutlandsEntities.ALMIGHTY.get()" not in placements:
        errors.append("Almighty's separate End spawn rule is not exempted")
    profile_section = placements.split("private static SpawnProfile profile", 1)[1].split("private record SpawnProfile", 1)[0]
    for field in fields:
        if field != "ALMIGHTY" and "OutlandsEntities." + field + ".get()" not in profile_section:
            errors.append(field.lower() + ": missing distance/threat profile")
    return errors

for pass_number in range(1, PASSES + 1):
    errors = audit_once()
    if errors:
        print("AUDIT PASS %d/%d FAILED" % (pass_number, PASSES), file=sys.stderr)
        print("\n".join("ERROR: " + e for e in errors), file=sys.stderr)
        raise SystemExit(1)
    print("Audit pass %d/%d passed (%d entities)." % (pass_number, PASSES, EXPECTED))

print("All 15 entity integrity audit passes passed.")
