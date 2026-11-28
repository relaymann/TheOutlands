package com.relaymann.theoutlands.sound;
import com.relaymann.theoutlands.TheOutlands;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class OutlandsSounds {
 public static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,TheOutlands.MOD_ID);
 public static final DeferredHolder<SoundEvent,SoundEvent> NULL_PRESENCE=register("null_presence");
 public static final DeferredHolder<SoundEvent,SoundEvent> NULL_APOSTLE_WHISPER=register("null_apostle_whisper");
 public static final DeferredHolder<SoundEvent,SoundEvent> NULL_APOSTLE_DEPARTURE=register("null_apostle_departure");
 public static final DeferredHolder<SoundEvent,SoundEvent> HUNTER_STALK=register("hunter_stalk");
 public static final DeferredHolder<SoundEvent,SoundEvent> CAVEJAR_STALK=register("cavejar_stalk");
 public static final DeferredHolder<SoundEvent,SoundEvent> STALKER_BREATH=register("stalker_breath");
 public static final DeferredHolder<SoundEvent,SoundEvent> STALKER_JOINT=register("stalker_joint");
 public static final DeferredHolder<SoundEvent,SoundEvent> STALKER_LUNGE=register("stalker_lunge");
 public static final DeferredHolder<SoundEvent,SoundEvent> HUNTER_POUNCE=register("hunter_pounce");
 public static final DeferredHolder<SoundEvent,SoundEvent> NIGHTMARE_SCREECH=register("nightmare_screech");
 public static final DeferredHolder<SoundEvent,SoundEvent> OBSERVER_CLICK=register("observer_click");
 public static final DeferredHolder<SoundEvent,SoundEvent> BURROWER_RISE=register("burrower_rise");
 public static final DeferredHolder<SoundEvent,SoundEvent> MIMIC_REVEAL=register("mimic_reveal");
 public static final DeferredHolder<SoundEvent,SoundEvent> STILLBORN_STONE=register("stillborn_stone");
 public static final DeferredHolder<SoundEvent,SoundEvent> STILLBORN_STRIKE=register("stillborn_strike");
 public static final DeferredHolder<SoundEvent,SoundEvent> AGITATED_WARNING=register("agitated_warning");
 public static final DeferredHolder<SoundEvent,SoundEvent> AGITATED_CHARGE=register("agitated_charge");
 public static final DeferredHolder<SoundEvent,SoundEvent> PILGRIM_BREATH=register("pilgrim_breath"), PILGRIM_HURT=register("pilgrim_hurt"), CEILING_CRAWL=register("ceiling_crawl"), CEILING_HIT=register("ceiling_hit"), COLOSSUS_STEP=register("colossus_step"), COLOSSUS_HURT=register("colossus_hurt"), PILGRIM_STEP=register("pilgrim_step"), CEILING_DROP=register("ceiling_drop"), COLOSSUS_WARNING=register("colossus_warning"), COLOSSUS_STOMP=register("colossus_stomp"), COLOSSUS_RUMBLE=register("colossus_rumble");
 private static DeferredHolder<SoundEvent,SoundEvent> register(String name){ResourceLocation id=ResourceLocation.fromNamespaceAndPath(TheOutlands.MOD_ID,name);return SOUNDS.register(name,()->SoundEvent.createVariableRangeEvent(id));}
 private static final List<String> CREATURE_AUDIO_IDS = List.of(
         "null","fear","death","almighty","null_apostle","cave_jar","stalker","observer",
         "hunter","burrower","mimic","stillborn_statue","agitated_one","lurker","howler",
         "dredge","pilgrim","ceiling_dweller","colossus","nightmare_watcher","nightmare_hound",
         "nightmare_wardened","nightmare_false_survivor","nightmare_unbound");
 private static Map<String, DeferredHolder<SoundEvent, SoundEvent>> registerCreatureLayer(String layer) {
     Map<String, DeferredHolder<SoundEvent, SoundEvent>> events = new HashMap<>();
     for (String id : CREATURE_AUDIO_IDS) events.put(id, register("creature_" + layer + "_" + id));
     return Map.copyOf(events);
 }
 private static SoundEvent creatureLayer(Map<String, DeferredHolder<SoundEvent, SoundEvent>> events, String id,
                                         DeferredHolder<SoundEvent, SoundEvent> fallback) {
     DeferredHolder<SoundEvent, SoundEvent> event = events.get(id);
     return (event == null ? fallback : event).get();
 }
 private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> CREATURE_AMBIENCE = registerCreatureLayer("ambient");
 private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> CREATURE_MOVEMENT = registerCreatureLayer("move");
 private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> CREATURE_ATTACKS = registerCreatureLayer("attack");
 private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> CREATURE_HURTS = registerCreatureLayer("hurt");
 private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> CREATURE_DEATHS = registerCreatureLayer("death");
 private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> CREATURE_SECONDARIES = registerCreatureLayer("secondary");
 public static SoundEvent creatureAmbient(String id) { return creatureLayer(CREATURE_AMBIENCE, id, NULL_PRESENCE); }
 public static SoundEvent creatureMove(String id) { return creatureLayer(CREATURE_MOVEMENT, id, STALKER_JOINT); }
 public static SoundEvent creatureAttack(String id) { return creatureLayer(CREATURE_ATTACKS, id, STALKER_LUNGE); }
 public static SoundEvent creatureHurt(String id) { return creatureLayer(CREATURE_HURTS, id, LURKER_HIT); }
 public static SoundEvent creatureDeath(String id) { return creatureLayer(CREATURE_DEATHS, id, DEATH_PRESENCE); }
 public static SoundEvent creatureSecondary(String id) { return creatureLayer(CREATURE_SECONDARIES, id, STALKER_JOINT); }

 public static final DeferredHolder<SoundEvent,SoundEvent> LURKER_BREATH=register("lurker_breath");
 public static final DeferredHolder<SoundEvent,SoundEvent> LURKER_HIT=register("lurker_hit");
 public static final DeferredHolder<SoundEvent,SoundEvent> HOWLER_BREATH=register("howler_breath");
 public static final DeferredHolder<SoundEvent,SoundEvent> HOWLER_CALL=register("howler_call");
 public static final DeferredHolder<SoundEvent,SoundEvent> HOWLER_HIT=register("howler_hit");
 public static final DeferredHolder<SoundEvent,SoundEvent> DREDGE_CRAWL=register("dredge_crawl");
 public static final DeferredHolder<SoundEvent,SoundEvent> DREDGE_LUNGE=register("dredge_lunge");
 public static final DeferredHolder<SoundEvent,SoundEvent> DREDGE_HIT=register("dredge_hit");
 public static final DeferredHolder<SoundEvent,SoundEvent> FEAR_PRESENCE=register("fear_presence");
 public static final DeferredHolder<SoundEvent,SoundEvent> DEATH_PRESENCE=register("death_presence");
 public static final DeferredHolder<SoundEvent,SoundEvent> ALMIGHTY_PRESENCE=register("almighty_presence");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_CABIN=register("structure_cabin");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_TOWER=register("structure_watchtower");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_BUNKER=register("structure_bunker");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_SHRINE=register("structure_shrine");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_OBSERVATORY=register("structure_observatory");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_ARCHIVE=register("structure_death_archive");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_RESEARCH=register("structure_research_facility");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_CATHEDRAL=register("structure_apostle_cathedral");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_SETTLEMENT=register("structure_forsaken_settlement");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_OUTPOST=register("structure_last_outpost");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_STATION=register("structure_forgotten_station");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_NULL_CHAMBER=register("structure_null_chamber");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_CRYPT=register("structure_hollow_crypt");
 public static final DeferredHolder<SoundEvent,SoundEvent> STRUCTURE_MONUMENT=register("structure_boundary_monument");
 public static final DeferredHolder<SoundEvent,SoundEvent> NIGHTMARE_WATCHER=register("nightmare_watcher");
 public static final DeferredHolder<SoundEvent,SoundEvent> NIGHTMARE_HOUND=register("nightmare_hound");
 public static final DeferredHolder<SoundEvent,SoundEvent> NIGHTMARE_WARDENED=register("nightmare_wardened");
 public static final DeferredHolder<SoundEvent,SoundEvent> NIGHTMARE_FALSE_SURVIVOR=register("nightmare_false_survivor");
 public static final DeferredHolder<SoundEvent,SoundEvent> NIGHTMARE_UNBOUND=register("nightmare_unbound");
 private OutlandsSounds(){}
}
