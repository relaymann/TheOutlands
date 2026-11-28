#!/usr/bin/env python3
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/theoutlands"
IDS = ("null fear death almighty null_apostle cave_jar stalker observer hunter burrower mimic "
       "stillborn_statue agitated_one lurker howler dredge pilgrim ceiling_dweller colossus "
       "nightmare_watcher nightmare_hound nightmare_wardened nightmare_false_survivor nightmare_unbound").split()
LAYERS = ("ambient", "move", "attack", "hurt", "death", "secondary")


def main():
    definitions = json.loads((ASSETS / "sounds.json").read_text(encoding="utf-8"))
    registry = (ROOT / "src/main/java/com/relaymann/theoutlands/sound/OutlandsSounds.java").read_text(encoding="utf-8")
    entity = (ROOT / "src/main/java/com/relaymann/theoutlands/entity/OutlandsGeoMonster.java").read_text(encoding="utf-8")
    generator = (ROOT / "tools/generate_entity_audio.py").read_text(encoding="utf-8")
    for layer in LAYERS:
        assert f'registerCreatureLayer("{layer}")' in registry, f"Missing sound registration layer: {layer}"
        assert 'creature_layer(creature, "' + layer + '"' in generator, f"Missing audio generator layer: {layer}"
    for name in IDS:
        assert f'"{name}"' in registry, f"Missing registry entry: {name}"
        for layer in LAYERS:
            event = f"creature_{layer}_{name}"
            assert event in definitions, f"Missing sound definition: {event}"
            sound = definitions[event]["sounds"][0]["name"]
            path = ASSETS / "sounds" / (sound.split(":", 1)[-1] + ".ogg")
            assert path.is_file() and path.stat().st_size > 128, f"Missing generated audio: {event}"
            with path.open("rb") as stream:
                assert stream.read(4) == b"OggS", f"Invalid OGG stream: {event}"
    for method in ("creatureAmbient", "creatureMove", "creatureAttack", "creatureHurt", "creatureDeath", "creatureSecondary"):
        assert f"OutlandsSounds.{method}(creatureId())" in entity, f"Missing runtime audio hook: {method}"
    print("Creature audio audit passed: 24 identities, 144 OGG layers, six registered and connected sound roles.")


if __name__ == "__main__":
    main()
