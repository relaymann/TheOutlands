#!/usr/bin/env python3
import json
import struct
from pathlib import Path

ROOT=Path("src/generated/resources/assets/theoutlands")
TEXTURES=Path("src/main/resources/assets/theoutlands/textures/entity")
SHARED_FEATURES=("lateral_rib_shell_l","lateral_rib_shell_r","sternum_keel","dorsal_lumbar_shell",
                "pelvic_front_shell","elbow_joint_l","elbow_joint_r","wrist_armor_l","wrist_armor_r",
                "knee_armor_l","knee_armor_r")
IDS=("null fear death almighty null_apostle cave_jar stalker observer hunter burrower mimic "
     "stillborn_statue agitated_one lurker howler dredge pilgrim ceiling_dweller colossus "
     "nightmare_watcher nightmare_hound nightmare_wardened nightmare_false_survivor nightmare_unbound").split()
animations=json.loads((ROOT/"animations/entity/outlands_monster.animation.json").read_text())["animations"]
sets={}
for entity in IDS:
    path=ROOT/"geo/entity"/(entity+".geo.json")
    if not path.is_file(): raise SystemExit("Missing generated geometry: "+entity)
    rig=json.loads(path.read_text())["minecraft:geometry"][0]
    texture_name=entity.removeprefix("nightmare_") if entity.startswith("nightmare_") else entity
    texture_path=(TEXTURES/"nightmare"/(texture_name+".png")) if entity.startswith("nightmare_") else (TEXTURES/(texture_name+".png"))
    if not texture_path.is_file(): raise SystemExit("Missing creature texture: "+entity)
    texture_data=texture_path.read_bytes()
    if texture_data[:8]!=b"\x89PNG\r\n\x1a\n": raise SystemExit("Invalid PNG texture: "+entity)
    texture_width,texture_height=struct.unpack(">II",texture_data[16:24])
    if (texture_width,texture_height)!=(rig["description"]["texture_width"],rig["description"]["texture_height"]):
        raise SystemExit("Texture atlas dimensions do not match geometry: "+entity)
    names={b["name"] for b in rig["bones"]}
    if len(names)!=len(rig["bones"]): raise SystemExit("%s has duplicate bone names"%entity)
    anatomy={n for n in names if n.startswith("anatomy_"+entity+"_")}
    if len(anatomy)<14: raise SystemExit("%s has too few anatomical structures (%d)"%(entity,len(anatomy)))
    missing_shared={"anatomy_"+entity+"_"+feature for feature in SHARED_FEATURES}-names
    if missing_shared: raise SystemExit("%s is missing shared structural details: %s"%(entity,sorted(missing_shared)))
    features={
        "stalker":("skull_ridge","finger_hooks_l","finger_hooks_r"),
        "hunter":("neck_trapezius","rib_l","rib_r","hooked_fingers_l","hooked_fingers_r"),
        "lurker":("hump","rib_l","rib_r","wrist_spurs_l","wrist_spurs_r"),
        "observer":("outer_eye_l","outer_eye_r","central_lens","neck_cables","crown_spines"),
        "stillborn_statue":("stone_collar","chest_slab","shoulder_pauldron_l","shoulder_pauldron_r","face_mask"),
        "nightmare_false_survivor":("mask_cheek_l","mask_cheek_r","throat_tendons","sternum_ribs","split_fingers_l","split_fingers_r"),
        "pilgrim":("hood_cowl","mantle_l","mantle_r","prayer_cords","sleeve_hands_l","sleeve_hands_r"),
        "agitated_one":("raised_collar","rib_spurs_l","rib_spurs_r","jaw_hooks","knuckle_bone_l","knuckle_bone_r"),
        "burrower":("shovel_brow","outer_mandible_l","outer_mandible_r","tooth_row_upper","tooth_row_lower","digging_blade_l","digging_blade_r","tail_segments","carapace_ridges"),
        "dredge":("angler_jaw_l","angler_jaw_r","needle_teeth","gill_frill_l","gill_frill_r","hook_fingers_l","hook_fingers_r","barbed_tail","sternal_ridges"),
        "howler":("throat_sac","jaw_hinge_l","jaw_hinge_r","fangs_upper","fangs_lower","forearm_hook_l","forearm_hook_r","hock_l","hock_r"),
        "nightmare_hound":("upper_jaw_plate","fangs_upper","fangs_lower","cheek_muscle_l","cheek_muscle_r","dewclaw_l","dewclaw_r","haunch_l","haunch_r","tail_spines"),
        "cave_jar":("jar_rim","shell_bulge","inner_rib_l","inner_rib_r","mandible_l","mandible_r","hooked_tips_l","hooked_tips_r"),
        "ceiling_dweller":("abdomen_sac","mouth_hooks","eye_cluster_l","eye_cluster_r","adhesive_pad_l","adhesive_pad_r","hooked_tarsus_0","hooked_tarsus_1","hooked_tarsus_2","hooked_tarsus_3"),
        "mimic":("split_face_l","split_face_r","inner_teeth","false_rib_cage","wrist_tendrils_l","wrist_tendrils_r","heel_spurs_l","heel_spurs_r"),
        "death":("hood_shadow","nasal_cavity","jaw_teeth","rib_arch_l","rib_arch_r","bone_sickle_l","bone_sickle_r","robe_tails"),
        "almighty":("halo_crown","faceless_mask","shoulder_mantle_l","shoulder_mantle_r","rib_cage_outer","floating_ribs","long_fingers_l","long_fingers_r"),
        "colossus":("towering_trapezius","layered_chest_plate","boulder_pauldron_l","boulder_pauldron_r","forearm_battering_ram_l","forearm_battering_ram_r","knee_spikes_l","knee_spikes_r","crown_bone"),
        "fear":("split_cranium_l","split_cranium_r","hollow_face","rib_spines_l","rib_spines_r","hanging_tendril_l","hanging_tendril_r","reverse_elbow_l","reverse_elbow_r"),
        "null":("void_face","void_eye_l","void_eye_r","floating_rib_l","floating_rib_r","void_aperture","reaching_fingers_l","reaching_fingers_r"),
        "null_apostle":("apostle_crown","stitched_mask","reliquary_chest","rib_spokes_l","rib_spokes_r","ceremonial_spines","split_hand_l","split_hand_r"),
        "nightmare_unbound":("fractured_crown_l","fractured_crown_r","open_maw","upper_fang_l","upper_fang_r","back_growth_l","back_growth_r","elongated_forearm_l","elongated_forearm_r","tendril_crown"),
        "nightmare_wardened":("warden_helm","helm_horns_l","helm_horns_r","layered_cuirass","shield_mantle_l","shield_mantle_r","spiked_gauntlet_l","spiked_gauntlet_r","greaves_l","greaves_r"),
        "nightmare_watcher":("optic_crown","primary_eye","secondary_eye_l","secondary_eye_r","observer_rib_l","observer_rib_r","watcher_tendrils_l","watcher_tendrils_r","long_fingers_l","long_fingers_r")
    }
    missing={"anatomy_"+entity+"_"+feature for feature in features.get(entity,())}-names
    if missing: raise SystemExit("%s is missing creature-specific anatomy: %s"%(entity,sorted(missing)))
    parents={b["name"]:b.get("parent") for b in rig["bones"]}
    for bone_name,parent in parents.items():
        if parent is not None and parent not in parents: raise SystemExit("%s has an invalid parent on %s"%(entity,bone_name))
        if bone_name.startswith("anatomy_"+entity+"_") and not next(b for b in rig["bones"] if b["name"]==bone_name).get("cubes"):
            raise SystemExit("%s has empty creature-specific geometry on %s"%(entity,bone_name))
    def bounds(bone_name):
        cubes=[c for b in rig["bones"] if b["name"]==bone_name for c in b.get("cubes",[])]
        if not cubes: raise SystemExit("%s is missing %s geometry"%(entity,bone_name))
        return (min(c["origin"][1] for c in cubes),max(c["origin"][1]+c["size"][1] for c in cubes))
    head=bounds("head")
    body=bounds("body")
    legs=[bounds(n) for n in ("left_leg","right_leg")]
    if min(v[0] for v in legs)<-0.01: raise SystemExit("%s feet extend below the ground plane"%entity)
    if (head[0]+head[1])/2 <= (body[0]+body[1])/2: raise SystemExit("%s head is not above its torso"%entity)
    if (body[0]+body[1])/2 <= sum((v[0]+v[1])/2 for v in legs)/2: raise SystemExit("%s torso is not above its legs"%entity)
    for bone in rig["bones"]:
        for cube_data in bone.get("cubes",[]):
            if any(value<=0 for value in cube_data["size"]): raise SystemExit("%s has a non-positive cube"%entity)
            uv=cube_data.get("uv")
            if isinstance(uv,list):
                if len(uv)!=2: raise SystemExit("%s has a malformed cube UV"%entity)
                u,v=map(float,uv)
                sx,sy,sz=map(float,cube_data["size"])
                uv_width=2*(sx+sz)
                uv_height=sy+2*sz
                if u<0 or v<0 or u+uv_width>rig["description"]["texture_width"]+1e-6 or v+uv_height>rig["description"]["texture_height"]+1e-6:
                    raise SystemExit("%s bone %s cube UV exceeds its texture atlas"%(entity,bone["name"]))
            if bone["name"].startswith("anatomy_"+entity+"_"):
                uv=cube_data.get("uv",[0,0])
                if len(uv)<2 or uv[0]<0 or uv[1]<0 or uv[0]>=rig["description"]["texture_width"] or uv[1]>=rig["description"]["texture_height"]:
                    raise SystemExit("%s has an out-of-atlas anatomical UV on %s"%(entity,bone["name"]))
    sets[entity]=anatomy
    for action in ("idle","walk","sprint","attack","death","alert"):
        clip=animations.get("animation.outlands."+action+"_"+entity)
        if not clip: raise SystemExit("Missing "+action+" clip for "+entity)
        missing=anatomy-set(clip.get("bones",{}))
        if missing: raise SystemExit("%s %s lacks animation for %s"%(entity,action,sorted(missing)))
        appendages=[n for n in names if n=="tail" or n.startswith("extra_leg_") or n in ("left_tendril","right_tendril")]
        for appendage in appendages:
            track=clip.get("bones",{}).get(appendage,{}).get("rotation",{})
            if len(track)<7: raise SystemExit("%s %s has an under-keyed appendage: %s"%(entity,action,appendage))
        for bone_name, channel in (("body","rotation"),("head","rotation"),("left_arm","rotation"),("right_arm","rotation"),("left_leg","rotation"),("right_leg","rotation")):
            track=clip.get("bones",{}).get(bone_name,{}).get(channel,{})
            if len(track)<7: raise SystemExit("%s %s has an under-keyed %s motion track"%(entity,action,bone_name))
        body_rotation=clip.get("bones",{}).get("body",{}).get("rotation",{})
        body_position=clip.get("bones",{}).get("body",{}).get("position",{})
        if len(body_position)<7: raise SystemExit("%s %s lacks layered body weight movement"% (entity,action))
        body_values=[float(value[0]) for value in body_rotation.values()]
        if max(body_values)-min(body_values)<1.0: raise SystemExit("%s %s has no meaningful body motion"% (entity,action))
        if action in ("walk","sprint") and not any(any(abs(float(v))>0 for v in value[:3]) for value in body_position.values()):
            raise SystemExit("%s %s lacks body weight transfer"% (entity,action))
        if action=="death" and abs(float(list(body_position.values())[-1][1]))<0.5:
            raise SystemExit("%s death lacks a final collapse pose"%entity)
        if action=="alert":
            if clip.get("loop") is not True:
                raise SystemExit("%s alert is not a looping awareness pose"%entity)
            for bone_name in anatomy:
                track=clip.get("bones",{}).get(bone_name,{}).get("rotation",{})
                moving=any(isinstance(value,list) and any(abs(float(v))>0 for v in value[:3]) for value in track.values())
                if not moving: raise SystemExit("%s alert has a static anatomy bone: %s"%(entity,bone_name))
        if entity in ("burrower","dredge","howler","nightmare_hound","cave_jar","ceiling_dweller","mimic","death","almighty","colossus","fear","null","null_apostle","nightmare_unbound","nightmare_wardened","nightmare_watcher") and action in ("sprint","attack"):
            for bone_name in anatomy:
                track=clip.get("bones",{}).get(bone_name,{}).get("rotation",{})
                moving=any(isinstance(value,list) and any(abs(float(v))>0 for v in value[:3]) for value in track.values())
                if not moving: raise SystemExit("%s %s has a static beast anatomy bone: %s"%(entity,action,bone_name))
for clip_name,clip in animations.items():
    duration=float(clip.get("animation_length",0))
    if duration<=0: raise SystemExit("Invalid animation duration: "+clip_name)
    for bone_name,channels in clip.get("bones",{}).items():
        for channel in ("rotation","position","scale"):
            for key in channels.get(channel,{}):
                try: time=float(key)
                except ValueError: raise SystemExit("Invalid keyframe time in "+clip_name)
                if time<0 or time>duration+0.001:
                    raise SystemExit("Keyframe outside animation duration: "+clip_name+" "+bone_name)
shared_clips=[(name,clip) for name,clip in animations.items()
              if not any(name.endswith("_"+entity) for entity in IDS)]
if not shared_clips: raise SystemExit("Missing shared creature action animations")
for clip_name, clip in shared_clips:
    clip_bones=set(clip.get("bones",{}))
    for entity, anatomy in sets.items():
        missing=anatomy-clip_bones
        if missing: raise SystemExit("%s lacks articulated anatomy for %s: %s"%(clip_name,entity,sorted(missing)))
        for bone_name in anatomy:
            track=clip.get("bones",{}).get(bone_name,{}).get("rotation",{})
            if len(track)<3: raise SystemExit("%s has an under-keyed shared anatomy track: %s"%(clip_name,bone_name))
if len({tuple(sorted(v)) for v in sets.values()})!=len(IDS):
    raise SystemExit("Creature anatomy signatures are not individually distinct")
print("Anatomy audit passed: 24 unique rigs, %d anatomical bones, 120 fully articulated creature clips."%sum(map(len,sets.values())))
