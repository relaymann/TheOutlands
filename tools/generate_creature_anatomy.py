#!/usr/bin/env python3
import copy
import json
import math
from pathlib import Path

SRC = Path("src/main/resources/assets/theoutlands")
OUT = Path("src/generated/resources/assets/theoutlands")
IDS = ("null fear death almighty null_apostle cave_jar stalker observer hunter burrower mimic "
       "stillborn_statue agitated_one lurker howler dredge pilgrim ceiling_dweller colossus "
       "nightmare_watcher nightmare_hound nightmare_wardened nightmare_false_survivor nightmare_unbound").split()
FAMILY = {
 "null":"eldritch","fear":"eldritch","death":"humanoid","almighty":"heavy",
 "null_apostle":"eldritch","cave_jar":"arthropod","stalker":"humanoid","observer":"eldritch",
 "hunter":"predator","burrower":"arthropod","mimic":"humanoid","stillborn_statue":"heavy",
 "agitated_one":"humanoid","lurker":"predator","howler":"predator","dredge":"predator",
 "pilgrim":"humanoid","ceiling_dweller":"predator","colossus":"heavy",
 "nightmare_watcher":"eldritch","nightmare_hound":"predator","nightmare_wardened":"heavy",
 "nightmare_false_survivor":"humanoid","nightmare_unbound":"eldritch"
}
FAMILY_SCALE = {"humanoid":1.0,"predator":1.12,"arthropod":1.08,"heavy":1.24,"eldritch":0.92}

def part(n, parent, pivot, cubes):
    return {"name":n,"parent":parent,"pivot":pivot,"cubes":cubes}
def cube(o,s,uv=(0,40)):
    return {"origin":o,"size":s,"uv":list(uv)}
def anatomy(e):
    p="anatomy_"+e+"_"; f=FAMILY[e]
    if f=="humanoid":
        a=[
          part(p+"brow_l","head",[-1.3,-4.5,-2], [cube([-2.1,-5,-2.5],[1.7,.7,.7])]),
          part(p+"brow_r","head",[1.3,-4.5,-2], [cube([.4,-5,-2.5],[1.7,.7,.7])]),
          part(p+"fangs","head",[0,-2,-2], [cube([-.4,-2.3,-3],[.8,1.5,.6]),cube([-1.5,-2.1,-2.8],[.5,1,.5]),cube([1,-2.1,-2.8],[.5,1,.5])]),
          part(p+"claws_l","left_arm",[0,18,-1], [cube([-.2,17,-2],[.5,2.5,.6]),cube([.7,17,-2],[.5,2.5,.6])]),
          part(p+"claws_r","right_arm",[0,18,-1], [cube([-.7,17,-2],[.5,2.5,.6]),cube([.2,17,-2],[.5,2.5,.6])]),
          part(p+"neck_tendon","body",[0,2,-1], [cube([-.4,2,-1.7],[.8,7,.5])])]
    elif f=="predator":
        a=[
          part(p+"muzzle","head",[0,-2,-2.5], [cube([-2.1,-3.2,-4.1],[4.2,2.4,2.4])]),
          part(p+"tusks","head",[0,-1.5,-3], [cube([-2,-2.2,-4],[.65,1.8,.7]),cube([1.35,-2.2,-4],[.65,1.8,.7])]),
          part(p+"mandible","jaw",[0,.3,-1.2], [cube([-1.8,.1,-2.1],[3.6,.7,1.5])]),
          part(p+"claws_l","left_arm",[0,12,-1], [cube([-.3,11,-2],[.65,2.5,.8]),cube([.55,11,-2],[.65,2.5,.8])]),
          part(p+"claws_r","right_arm",[0,12,-1], [cube([-1,11,-2],[.65,2.5,.8]),cube([-.15,11,-2],[.65,2.5,.8])]),
          part(p+"dorsal_spines","body",[0,4,1.6], [cube([-1,4,1.5],[2,5,1.1]),cube([-1,8,1.5],[2,4,1.1])])]
    elif f=="arthropod":
        a=[
          part(p+"mandible_l","head",[-2,-2,-2], [cube([-3.6,-2.5,-4.5],[1.4,1.2,3])]),
          part(p+"mandible_r","head",[2,-2,-2], [cube([2.2,-2.5,-4.5],[1.4,1.2,3])]),
          part(p+"feeler_l","head",[-1.6,-4,-1.8], [cube([-2,-7,-2.2],[.45,3.2,.45])]),
          part(p+"feeler_r","head",[1.6,-4,-1.8], [cube([1.55,-7,-2.2],[.45,3.2,.45])]),
          part(p+"carapace","body",[0,2,1], [cube([-2,2,1],[4,2,7])]),
          part(p+"diggers","left_arm",[0,9,-1], [cube([-.4,8,-2],[.8,3.5,1.1]),cube([.6,8,-2],[.8,3.5,1.1])])]
    elif f=="heavy":
        a=[
          part(p+"brow_plate","head",[0,-5,-1.8], [cube([-3.5,-6.2,-2.7],[7,1.8,1.2])]),
          part(p+"tusk_l","head",[-2,-1,-2], [cube([-2.9,-1.2,-3.3],[.9,2.8,1])]),
          part(p+"tusk_r","head",[2,-1,-2], [cube([2,-1.2,-3.3],[.9,2.8,1])]),
          part(p+"knuckles_l","left_arm",[0,15,0], [cube([-.5,14,-2.2],[2.1,2,4.4])]),
          part(p+"knuckles_r","right_arm",[0,15,0], [cube([-1.6,14,-2.2],[2.1,2,4.4])]),
          part(p+"shoulder_tendons","body",[0,3,0], [cube([-4,3,-1],[1,7,2]),cube([3,3,-1],[1,7,2])])]
    else:
        a=[
          part(p+"crown_l","head",[-1.7,-6,-.5], [cube([-2.7,-10,-.9],[.7,4,1])]),
          part(p+"crown_r","head",[1.7,-6,-.5], [cube([2,-9,-.9],[.7,3,1])]),
          part(p+"split_jaw_l","jaw",[-1,0,-1], [cube([-2.3,.2,-2.8],[1.8,1,1.8])]),
          part(p+"split_jaw_r","jaw",[1,0,-1], [cube([.5,.2,-2.8],[1.8,1,1.8])]),
          part(p+"tendril_l","body",[-2,3,1], [cube([-2.4,3,1],[.55,8,.55])]),
          part(p+"tendril_r","body",[2,3,1], [cube([1.85,3,1],[.55,6,.55])])]
    if e == "almighty":
        a += [
          part(p+"halo_crown","head",[0,-9,0], [cube([-6,-10,-1],[12,1.2,2],(0,48)),cube([-1,-13,-.6],[2,3,.8],(16,48))]),
          part(p+"faceless_mask","head",[0,-4,-2], [cube([-4,-5,-4.8],[8,4,1.2],(24,48))]),
          part(p+"shoulder_mantle_l","left_arm",[0,1,0], [cube([4,1,-4],[6,6,8],(32,48))]),
          part(p+"shoulder_mantle_r","right_arm",[0,1,0], [cube([-10,1,-4],[6,6,8],(32,48))]),
          part(p+"rib_cage_outer","body",[0,5,-2], [cube([-5,4,-3.5],[1.4,9,1.2],(40,48)),cube([3.6,4,-3.5],[1.4,9,1.2],(40,48))]),
          part(p+"floating_ribs","body",[0,8,-2], [cube([-4,8,-4],[8,1,1],(48,48)),cube([-3.5,11,-4],[7,1,1],(48,48))]),
          part(p+"long_fingers_l","left_arm",[0,20,-1], [cube([6,19,-2.5],[.7,5,.7],(0,56)),cube([7,19,-2.5],[.7,4,.7],(8,56))]),
          part(p+"long_fingers_r","right_arm",[0,20,-1], [cube([-6.7,19,-2.5],[.7,5,.7],(0,56)),cube([-7.7,19,-2.5],[.7,4,.7],(8,56))])]
    if e == "colossus":
        a += [
          part(p+"towering_trapezius","body",[0,1,0], [cube([-8,1,-4],[16,7,8],(0,48))]),
          part(p+"layered_chest_plate","body",[0,7,-2], [cube([-7,6,-5],[14,8,2],(16,48)),cube([-5.5,13,-5],[11,2,2],(32,48))]),
          part(p+"boulder_pauldron_l","left_arm",[0,1,0], [cube([5,1,-4],[7,8,8],(40,48))]),
          part(p+"boulder_pauldron_r","right_arm",[0,1,0], [cube([-12,1,-4],[7,8,8],(40,48))]),
          part(p+"forearm_battering_ram_l","left_arm",[0,13,-1], [cube([6,12,-4],[4,7,8],(0,56))]),
          part(p+"forearm_battering_ram_r","right_arm",[0,13,-1], [cube([-10,12,-4],[4,7,8],(0,56))]),
          part(p+"knee_spikes_l","left_leg",[0,10,0], [cube([1,9,-3],[3,4,6],(16,56))]),
          part(p+"knee_spikes_r","right_leg",[0,10,0], [cube([-4,9,-3],[3,4,6],(16,56))]),
          part(p+"crown_bone","head",[0,-6,0], [cube([-5,-8,-3],[10,2,6],(32,56))])]
    if e == "fear":
        a += [
          part(p+"split_cranium_l","head",[-2,-5,-1], [cube([-4,-7,-3],[3.5,5,5],(0,48))]),
          part(p+"split_cranium_r","head",[2,-5,1], [cube([.5,-8,-2],[3.5,6,4],(12,48))]),
          part(p+"hollow_face","head",[0,-3,-3], [cube([-2.5,-4,-5],[5,3,.8],(24,48))]),
          part(p+"rib_spines_l","body",[-3,5,-1], [cube([-5,4,-3],[1,8,1],(32,48)),cube([-5.5,8,-3],[1,6,1],(40,48))]),
          part(p+"rib_spines_r","body",[3,5,-1], [cube([4,4,-3],[1,8,1],(32,48)),cube([4.5,8,-3],[1,6,1],(40,48))]),
          part(p+"hanging_tendril_l","body",[-4,11,1], [cube([-4.5,11,1],[.7,9,.7],(0,56))]),
          part(p+"hanging_tendril_r","body",[4,10,1], [cube([3.8,10,1],[.7,11,.7],(8,56))]),
          part(p+"reverse_elbow_l","left_arm",[0,9,0], [cube([5,8,-2],[2,3,4],(16,56))]),
          part(p+"reverse_elbow_r","right_arm",[0,9,0], [cube([-7,8,-2],[2,3,4],(16,56))])]
    if e == "null":
        a += [
          part(p+"void_face","head",[0,-4,-3], [cube([-4,-6,-5],[8,4,.8],(0,48))]),
          part(p+"void_eye_l","head",[-2,-4,-4], [cube([-3,-5,-5.2],[1.4,1.5,.6],(12,48))]),
          part(p+"void_eye_r","head",[2,-4,-4], [cube([1.6,-5,-5.2],[1.4,1.5,.6],(12,48))]),
          part(p+"floating_rib_l","body",[-3,5,-1], [cube([-4.5,4,-3],[1,7,1],(24,48))]),
          part(p+"floating_rib_r","body",[3,5,-1], [cube([3.5,4,-3],[1,7,1],(24,48))]),
          part(p+"void_aperture","body",[0,7,-2], [cube([-2,6,-3.8],[4,5,.8],(32,48))]),
          part(p+"reaching_fingers_l","left_arm",[0,20,-1], [cube([6,19,-2],[.7,5,.7],(40,48)),cube([7,19,-2],[.7,4,.7],(48,48))]),
          part(p+"reaching_fingers_r","right_arm",[0,20,-1], [cube([-6.7,19,-2],[.7,5,.7],(40,48)),cube([-7.7,19,-2],[.7,4,.7],(48,48))])]
    if e == "null_apostle":
        a += [
          part(p+"apostle_crown","head",[0,-8,0], [cube([-4,-9,-1],[8,2,2],(0,48)),cube([-1,-12,-.6],[2,3,1.2],(12,48))]),
          part(p+"stitched_mask","head",[0,-4,-2], [cube([-3.8,-5,-4.5],[7.6,3,.9],(24,48))]),
          part(p+"reliquary_chest","body",[0,5,-2], [cube([-4.5,4,-4],[9,8,1.2],(32,48))]),
          part(p+"rib_spokes_l","body",[-3,7,-1], [cube([-5,6,-3],[1.1,7,1],(40,48)),cube([-4.5,10,-3],[1.1,6,1],(48,48))]),
          part(p+"rib_spokes_r","body",[3,7,-1], [cube([3.9,6,-3],[1.1,7,1],(40,48)),cube([3.4,10,-3],[1.1,6,1],(48,48))]),
          part(p+"ceremonial_spines","body",[0,1,2], [cube([-3,1,2],[.8,8,.8],(0,56)),cube([2.2,1,2],[.8,10,.8],(8,56))]),
          part(p+"split_hand_l","left_arm",[0,20,-1], [cube([6,19,-2],[.7,5,.7],(16,56)),cube([7,19,-2],[.7,4,.7],(24,56))]),
          part(p+"split_hand_r","right_arm",[0,20,-1], [cube([-6.7,19,-2],[.7,5,.7],(16,56)),cube([-7.7,19,-2],[.7,4,.7],(24,56))])]
    if e == "nightmare_unbound":
        a += [
          part(p+"fractured_crown_l","head",[-3,-7,0], [cube([-5,-10,-1],[2,5,2],(0,48))]),
          part(p+"fractured_crown_r","head",[3,-7,0], [cube([3,-11,-1],[2,6,2],(8,48))]),
          part(p+"open_maw","jaw",[0,0,-2], [cube([-3,0,-4],[6,3,1],(16,48))]),
          part(p+"upper_fang_l","head",[-2,-2,-3], [cube([-2.8,-2,-4.2],[.8,3,.8],(24,48))]),
          part(p+"upper_fang_r","head",[2,-2,-3], [cube([2,-2,-4.2],[.8,3,.8],(24,48))]),
          part(p+"back_growth_l","body",[-4,4,2], [cube([-6,3,2],[2,8,2],(32,48)),cube([-6,8,3],[1.5,7,1.5],(40,48))]),
          part(p+"back_growth_r","body",[4,4,2], [cube([4,3,2],[2,8,2],(32,48)),cube([4.5,8,3],[1.5,7,1.5],(40,48))]),
          part(p+"elongated_forearm_l","left_arm",[0,16,-1], [cube([5,15,-3],[2,7,4],(0,56))]),
          part(p+"elongated_forearm_r","right_arm",[0,16,-1], [cube([-7,15,-3],[2,7,4],(0,56))]),
          part(p+"tendril_crown","head",[0,-8,0], [cube([-.4,-12,1],[.8,4,.8],(48,56))])]
    if e == "nightmare_wardened":
        a += [
          part(p+"warden_helm","head",[0,-7,-1], [cube([-5,-8,-4],[10,3,6],(0,48))]),
          part(p+"helm_horns_l","head",[-4,-6,0], [cube([-6,-10,-.8],[1.4,4,1.6],(12,48))]),
          part(p+"helm_horns_r","head",[4,-6,0], [cube([4.6,-10,-.8],[1.4,4,1.6],(12,48))]),
          part(p+"layered_cuirass","body",[0,5,-2], [cube([-6,4,-4],[12,8,1.5],(24,48)),cube([-5,10,-4.5],[10,3,1.5],(32,48))]),
          part(p+"shield_mantle_l","left_arm",[0,2,0], [cube([4,2,-4],[6,7,8],(40,48))]),
          part(p+"shield_mantle_r","right_arm",[0,2,0], [cube([-10,2,-4],[6,7,8],(40,48))]),
          part(p+"spiked_gauntlet_l","left_arm",[0,15,-1], [cube([6,14,-3],[3,5,6],(0,56)),cube([8,15,-3],[1,4,1],(8,56))]),
          part(p+"spiked_gauntlet_r","right_arm",[0,15,-1], [cube([-9,14,-3],[3,5,6],(0,56)),cube([-9,15,-3],[1,4,1],(8,56))]),
          part(p+"greaves_l","left_leg",[0,16,0], [cube([.2,15,-3],[3,6,6],(16,56))]),
          part(p+"greaves_r","right_leg",[0,16,0], [cube([-3.2,15,-3],[3,6,6],(16,56))])]
    if e == "nightmare_watcher":
        a += [
          part(p+"optic_crown","head",[0,-8,0], [cube([-4,-9,-2],[8,2,4],(0,48))]),
          part(p+"primary_eye","head",[0,-4,-3], [cube([-2,-5,-5],[4,2,.8],(12,48))]),
          part(p+"secondary_eye_l","head",[-2,-3,-3], [cube([-4,-4,-4.8],[1.5,1.5,.8],(20,48))]),
          part(p+"secondary_eye_r","head",[2,-3,-3], [cube([2.5,-4,-4.8],[1.5,1.5,.8],(20,48))]),
          part(p+"observer_rib_l","body",[-3,5,-1], [cube([-4.5,4,-3],[1,8,1],(28,48))]),
          part(p+"observer_rib_r","body",[3,5,-1], [cube([3.5,4,-3],[1,8,1],(28,48))]),
          part(p+"watcher_tendrils_l","body",[-4,10,1], [cube([-4.5,10,1],[.7,8,.7],(36,48))]),
          part(p+"watcher_tendrils_r","body",[4,10,1], [cube([3.8,10,1],[.7,10,.7],(36,48))]),
          part(p+"long_fingers_l","left_arm",[0,20,-1], [cube([6,19,-2],[.7,5,.7],(44,48)),cube([7,19,-2],[.7,4,.7],(48,48))]),
          part(p+"long_fingers_r","right_arm",[0,20,-1], [cube([-6.7,19,-2],[.7,5,.7],(44,48)),cube([-7.7,19,-2],[.7,4,.7],(48,48))])]
    if e == "stalker":
        a += [
          part(p+"skull_ridge","head",[0,-6,-1], [cube([-1.8,-7,-2.3],[3.6,1.2,2.8],(0,48))]),
          part(p+"finger_hooks_l","left_arm",[0,21,-1], [cube([3.5,21,-2.1],[.65,2.8,.65],(8,48)),cube([4.35,21,-2.1],[.65,2.8,.65],(8,48))]),
          part(p+"finger_hooks_r","right_arm",[0,21,-1], [cube([-5,21,-2.1],[.65,2.8,.65],(8,48)),cube([-4.15,21,-2.1],[.65,2.8,.65],(8,48))])]
    elif e == "hunter":
        a += [
          part(p+"neck_trapezius","body",[0,1,-1], [cube([-3.8,1,-2.5],[7.6,4.5,1.2],(0,48))]),
          part(p+"rib_l","body",[-2,6,-1.5], [cube([-3.8,5,-2.8],[1.1,5,.9],(12,48)),cube([-3.4,10,-2.5],[1,2,.8],(12,48))]),
          part(p+"rib_r","body",[2,6,-1.5], [cube([2.7,5,-2.8],[1.1,5,.9],(12,48)),cube([2.4,10,-2.5],[1,2,.8],(12,48))]),
          part(p+"hooked_fingers_l","left_arm",[0,18,-1], [cube([6.2,18,-3.5],[.7,3,.8],(20,48)),cube([7,18,-3.5],[.7,2.2,.8],(20,48))]),
          part(p+"hooked_fingers_r","right_arm",[0,18,-1], [cube([-7.7,18,-3.5],[.7,3,.8],(20,48)),cube([-8.5,18,-3.5],[.7,2.2,.8],(20,48))])]
    elif e == "lurker":
        a += [
          part(p+"hump","body",[0,2,1.5], [cube([-4.5,2,1.5],[9,5,3],(0,48))]),
          part(p+"rib_l","body",[-3,4,-2], [cube([-4.7,3,-3.8],[1.2,5,1],(12,48)),cube([-4.4,7,-3.8],[1.2,4,1],(12,48))]),
          part(p+"rib_r","body",[3,4,-2], [cube([3.5,3,-3.8],[1.2,5,1],(12,48)),cube([3.2,7,-3.8],[1.2,4,1],(12,48))]),
          part(p+"wrist_spurs_l","left_arm",[0,17,-1], [cube([8,16,-2.8],[1.4,3,1.2],(20,48))]),
          part(p+"wrist_spurs_r","right_arm",[0,17,-1], [cube([-9.4,16,-2.8],[1.4,3,1.2],(20,48))])]
    elif e == "observer":
        a += [
          part(p+"outer_eye_l","head",[-2.3,-4,-3.8], [cube([-3.7,-5.3,-4.9],[2.2,2.2,.65],(0,48))]),
          part(p+"outer_eye_r","head",[2.3,-4,-3.8], [cube([1.5,-5.3,-4.9],[2.2,2.2,.65],(0,48))]),
          part(p+"central_lens","head",[0,-3.5,-4], [cube([-1.5,-4.8,-5.2],[3,2.6,.7],(16,48))]),
          part(p+"neck_cables","body",[0,2,0], [cube([-.35,2,-1.9],[.7,8,.7],(32,48)),cube([-.9,3,1.4],[.55,7,.55],(32,48))]),
          part(p+"crown_spines","head",[0,-6,0], [cube([-3,-7,.8],[.7,3,.8],(40,48)),cube([2.3,-7,.8],[.7,3,.8],(40,48))])]
    elif e == "stillborn_statue":
        a += [
          part(p+"stone_collar","body",[0,1,-1], [cube([-5.8,1,-4.8],[11.6,3,1.2],(0,48))]),
          part(p+"chest_slab","body",[0,5,-1], [cube([-4.1,4,-4.8],[8.2,7,1.3],(16,48))]),
          part(p+"shoulder_pauldron_l","left_arm",[0,3,0], [cube([4.7,2,-3.2],[5,4,6.4],(32,48))]),
          part(p+"shoulder_pauldron_r","right_arm",[0,3,0], [cube([-9.7,2,-3.2],[5,4,6.4],(32,48))]),
          part(p+"face_mask","head",[0,-5,-2], [cube([-3.6,-6.5,-4.9],[7.2,3.5,1.1],(0,48))])]
    elif e == "nightmare_false_survivor":
        a += [
          part(p+"mask_cheek_l","head",[-2,-3,-2], [cube([-3.1,-4.8,-3.5],[1.8,3.5,1.1],(0,48))]),
          part(p+"mask_cheek_r","head",[2,-3,-2], [cube([1.3,-4.8,-3.5],[1.8,3.5,1.1],(0,48))]),
          part(p+"throat_tendons","body",[0,1,-1], [cube([-.55,1,-2.5],[1.1,8,.8],(16,48)),cube([-1.7,2,-2.3],[.55,6,.7],(16,48)),cube([1.15,2,-2.3],[.55,6,.7],(16,48))]),
          part(p+"sternum_ribs","body",[0,6,-1], [cube([-2.7,5,-2.8],[.7,5,.7],(32,48)),cube([2,5,-2.8],[.7,5,.7],(32,48))]),
          part(p+"split_fingers_l","left_arm",[0,13,-1], [cube([5.9,14,-2.8],[.55,3,.55],(40,48)),cube([6.7,14,-2.8],[.55,2,.55],(40,48))]),
          part(p+"split_fingers_r","right_arm",[0,13,-1], [cube([-7.1,14,-2.8],[.55,3,.55],(40,48)),cube([-7.9,14,-2.8],[.55,2,.55],(40,48))])]
    elif e == "pilgrim":
        a += [
          part(p+"hood_cowl","head",[0,-6,-1], [cube([-3.8,-7.8,-3.9],[7.6,2.3,7.1],(0,96))]),
          part(p+"mantle_l","body",[-3,1,0], [cube([-5.8,1,-3.9],[2.2,7,7.8],(16,96))]),
          part(p+"mantle_r","body",[3,1,0], [cube([3.6,1,-3.9],[2.2,7,7.8],(16,96))]),
          part(p+"prayer_cords","body",[0,3,-3], [cube([-.25,3,-4.1],[.5,10,.6],(32,96)),cube([-.9,11,-4.1],[1.8,.7,.6],(32,96))]),
          part(p+"sleeve_hands_l","left_arm",[0,19,-1], [cube([6.8,18,-2.8],[2.2,4.5,5.6],(40,96))]),
          part(p+"sleeve_hands_r","right_arm",[0,19,-1], [cube([-9,18,-2.8],[2.2,4.5,5.6],(40,96))])]
    elif e == "agitated_one":
        a += [
          part(p+"raised_collar","body",[0,1,-1], [cube([-3.7,1,-2.8],[7.4,3,1.2],(0,48))]),
          part(p+"rib_spurs_l","body",[-2,6,-1], [cube([-3.6,5,-3],[1.2,4,1.1],(12,48)),cube([-3.1,9,-3],[1.1,3,1.1],(12,48))]),
          part(p+"rib_spurs_r","body",[2,6,-1], [cube([2.4,5,-3],[1.2,4,1.1],(12,48)),cube([2,9,-3],[1.1,3,1.1],(12,48))]),
          part(p+"jaw_hooks","jaw",[0,.5,-1], [cube([-2.3,.2,-4.2],[.7,2.5,.8],(24,48)),cube([1.6,.2,-4.2],[.7,2.5,.8],(24,48))]),
          part(p+"knuckle_bone_l","left_arm",[0,15,-1], [cube([4.4,15,-2.3],[1.8,2.2,4.6],(36,48))]),
          part(p+"knuckle_bone_r","right_arm",[0,15,-1], [cube([-6.2,15,-2.3],[1.8,2.2,4.6],(36,48))])]
    elif e == "burrower":
        a += [
          part(p+"shovel_brow","head",[0,-4,-2], [cube([-4.8,-5.5,-5.3],[9.6,1.8,2.1],(0,48))]),
          part(p+"outer_mandible_l","head",[-3,-1,-3], [cube([-4.5,-1.5,-6.2],[1.2,2.4,3.2],(12,48))]),
          part(p+"outer_mandible_r","head",[3,-1,-3], [cube([3.3,-1.5,-6.2],[1.2,2.4,3.2],(12,48))]),
          part(p+"tooth_row_upper","head",[0,-1,-4], [cube([-2.8,-1.4,-6.7],[1.1,1.1,1.1],(24,48)),cube([-.55,-1.4,-6.9],[1.1,1.1,1.1],(24,48)),cube([1.7,-1.4,-6.7],[1.1,1.1,1.1],(24,48))]),
          part(p+"tooth_row_lower","jaw",[0,.4,-2], [cube([-2.4,.2,-3.4],[.9,1.2,1],(32,48)),cube([-.45,.2,-3.6],[.9,1.2,1],(32,48)),cube([1.5,.2,-3.4],[.9,1.2,1],(32,48))]),
          part(p+"digging_blade_l","left_arm",[0,10,-1], [cube([7.2,10,-3.2],[2.2,4,6.4],(40,48)),cube([7.5,12,-4.2],[1.8,4,1.4],(48,48))]),
          part(p+"digging_blade_r","right_arm",[0,10,-1], [cube([-9.4,10,-3.2],[2.2,4,6.4],(40,48)),cube([-9.3,12,-4.2],[1.8,4,1.4],(48,48))]),
          part(p+"tail_segments","tail",[0,4,0], [cube([-1.5,4,9],[3,2.5,2.5],(0,56)),cube([-1.3,4,12],[2.6,2.2,2.4],(12,56)),cube([-1,4,15],[2,1.8,2.2],(24,56))]),
          part(p+"carapace_ridges","body",[0,2,1], [cube([-4.8,5,2],[1.1,2,5],(32,56)),cube([3.7,5,2],[1.1,2,5],(32,56))])]
    elif e == "dredge":
        a += [
          part(p+"angler_jaw_l","head",[-2,-1,-3], [cube([-3.8,-.5,-6.4],[1.5,2.1,3.4],(0,48))]),
          part(p+"angler_jaw_r","head",[2,-1,-3], [cube([2.3,-.5,-6.4],[1.5,2.1,3.4],(12,48))]),
          part(p+"needle_teeth","jaw",[0,.5,-2], [cube([-2.7,.2,-3.5],[.55,1.7,.7],(24,48)),cube([-1.3,.2,-3.7],[.55,1.7,.7],(24,48)),cube([.2,.2,-3.7],[.55,1.7,.7],(24,48)),cube([1.6,.2,-3.5],[.55,1.7,.7],(24,48))]),
          part(p+"gill_frill_l","body",[-5,3,-1], [cube([-6.4,3,-1.8],[1.2,5,3.6],(32,48)),cube([-7,4,-1.4],[.7,4,2.8],(40,48))]),
          part(p+"gill_frill_r","body",[5,3,-1], [cube([5.2,3,-1.8],[1.2,5,3.6],(32,48)),cube([6.3,4,-1.4],[.7,4,2.8],(40,48))]),
          part(p+"hook_fingers_l","left_arm",[0,14,-1], [cube([10.1,13,-4],[.9,3.2,1],(48,48)),cube([10.8,13,-4],[.8,2.5,1],(48,48))]),
          part(p+"hook_fingers_r","right_arm",[0,14,-1], [cube([-11,13,-4],[.9,3.2,1],(48,48)),cube([-11.8,13,-4],[.8,2.5,1],(48,48))]),
          part(p+"barbed_tail","tail",[0,4,0], [cube([-1.2,4,8],[2.4,2,2.4],(0,56)),cube([-1,4,11],[2,1.8,2],(12,56)),cube([-.7,4,14],[1.4,1.5,2],(24,56))]),
          part(p+"sternal_ridges","body",[0,3,-2], [cube([-3.8,3,-3.1],[1,4,1],(32,56)),cube([2.8,3,-3.1],[1,4,1],(32,56))])]
    elif e == "howler":
        a += [
          part(p+"throat_sac","body",[0,3,-2], [cube([-2.7,3,-4],[5.4,7,2.1],(0,48))]),
          part(p+"jaw_hinge_l","head",[-2.5,-1,-3], [cube([-3.4,-1.5,-4.5],[1.2,2.4,2],(12,48))]),
          part(p+"jaw_hinge_r","head",[2.5,-1,-3], [cube([2.2,-1.5,-4.5],[1.2,2.4,2],(12,48))]),
          part(p+"fangs_upper","head",[0,-1,-4], [cube([-2.6,-1,-5.1],[.8,1.7,.8],(24,48)),cube([1.8,-1,-5.1],[.8,1.7,.8],(24,48))]),
          part(p+"fangs_lower","jaw",[0,.5,-2], [cube([-2,.4,-3.6],[.8,1.6,.8],(32,48)),cube([1.2,.4,-3.6],[.8,1.6,.8],(32,48))]),
          part(p+"forearm_hook_l","left_arm",[0,16,-1], [cube([6.5,15,-3.5],[1.1,3.4,1.1],(40,48)),cube([7.3,15,-3.5],[1,2.7,1],(40,48))]),
          part(p+"forearm_hook_r","right_arm",[0,16,-1], [cube([-7.6,15,-3.5],[1.1,3.4,1.1],(40,48)),cube([-8.4,15,-3.5],[1,2.7,1],(40,48))]),
          part(p+"hock_l","left_leg",[0,23,0], [cube([.1,22,-1.8],[2.8,4,3.6],(48,48))]),
          part(p+"hock_r","right_leg",[0,23,0], [cube([-2.9,22,-1.8],[2.8,4,3.6],(48,48))])]
    elif e == "nightmare_hound":
        a += [
          part(p+"upper_jaw_plate","head",[0,-4,-3], [cube([-4.9,-5,-6.5],[9.8,2.2,3.4],(0,48))]),
          part(p+"fangs_upper","head",[0,-1,-4], [cube([-3.3,-1.4,-7.2],[1,2.4,1],(12,48)),cube([2.3,-1.4,-7.2],[1,2.4,1],(12,48)),cube([-.5,-1.4,-7.5],[1,2.7,1],(12,48))]),
          part(p+"fangs_lower","jaw",[0,.6,-2], [cube([-2.7,.4,-4.1],[.9,2,1],(24,48)),cube([1.8,.4,-4.1],[.9,2,1],(24,48))]),
          part(p+"cheek_muscle_l","head",[-3,-2,-2], [cube([-4.8,-3.2,-4.5],[1.7,3.2,2.4],(32,48))]),
          part(p+"cheek_muscle_r","head",[3,-2,-2], [cube([3.1,-3.2,-4.5],[1.7,3.2,2.4],(32,48))]),
          part(p+"dewclaw_l","left_arm",[0,10,-1], [cube([10,9,-3.5],[1.4,2.5,1.4],(40,48))]),
          part(p+"dewclaw_r","right_arm",[0,10,-1], [cube([-11.4,9,-3.5],[1.4,2.5,1.4],(40,48))]),
          part(p+"haunch_l","left_leg",[0,12,0], [cube([.1,10,-2.8],[5,5,5.6],(0,56))]),
          part(p+"haunch_r","right_leg",[0,12,0], [cube([-5.1,10,-2.8],[5,5,5.6],(0,56))]),
          part(p+"tail_spines","tail",[0,5,0], [cube([-1.4,5,11],[2.8,2,2],(32,56)),cube([-1.1,5,14],[2.2,1.8,2],(40,56))])]
    elif e == "cave_jar":
        a += [
          part(p+"jar_rim","body",[0,1,0], [cube([-5.4,1,-3.9],[10.8,1.4,7.8],(0,48))]),
          part(p+"shell_bulge","body",[0,7,0], [cube([-5.8,7,-4.2],[11.6,7,8.4],(12,48))]),
          part(p+"inner_rib_l","body",[-3,5,-2], [cube([-4.2,4,-3.8],[1,8,1.2],(24,48)),cube([-3.8,10,-3.8],[1,4,1.2],(24,48))]),
          part(p+"inner_rib_r","body",[3,5,-2], [cube([3.2,4,-3.8],[1,8,1.2],(24,48)),cube([2.8,10,-3.8],[1,4,1.2],(24,48))]),
          part(p+"mandible_l","head",[-2,-1,-2], [cube([-3.3,-1.5,-5.5],[1.1,2.8,2.4],(32,48))]),
          part(p+"mandible_r","head",[2,-1,-2], [cube([2.2,-1.5,-5.5],[1.1,2.8,2.4],(32,48))]),
          part(p+"hooked_tips_l","left_arm",[0,18,-1], [cube([7.2,17,-3.5],[.9,3,1],(40,48)),cube([8,17,-3.5],[.9,2.2,1],(40,48))]),
          part(p+"hooked_tips_r","right_arm",[0,18,-1], [cube([-8.1,17,-3.5],[.9,3,1],(40,48)),cube([-9,17,-3.5],[.9,2.2,1],(40,48))])]
    elif e == "ceiling_dweller":
        a += [
          part(p+"abdomen_sac","body",[0,2,1], [cube([-4.6,2,-1],[9.2,4,8],(0,48))]),
          part(p+"mouth_hooks","jaw",[0,.5,-1], [cube([-2.8,.2,-4.2],[.8,2.4,1],(12,48)),cube([2,.2,-4.2],[.8,2.4,1],(12,48))]),
          part(p+"eye_cluster_l","head",[-2,-3,-2], [cube([-3.4,-4,-4.7],[1.4,1.5,.6],(24,48)),cube([-2.4,-5,-4.7],[1.1,1,.6],(24,48))]),
          part(p+"eye_cluster_r","head",[2,-3,-2], [cube([2,-4,-4.7],[1.4,1.5,.6],(24,48)),cube([1.3,-5,-4.7],[1.1,1,.6],(24,48))]),
          part(p+"adhesive_pad_l","left_arm",[0,15,-1], [cube([7.2,14,-3],[2.2,2.2,6],(32,48))]),
          part(p+"adhesive_pad_r","right_arm",[0,15,-1], [cube([-9.4,14,-3],[2.2,2.2,6],(32,48))]),
          part(p+"hooked_tarsus_0","extra_leg_0",[0,3,0], [cube([-19,2,-4],[2,2,2],(40,48))]),
          part(p+"hooked_tarsus_1","extra_leg_1",[0,3,0], [cube([17,2,-4],[2,2,2],(40,48))]),
          part(p+"hooked_tarsus_2","extra_leg_2",[0,3,0], [cube([-19,2,1],[2,2,2],(40,48))]),
          part(p+"hooked_tarsus_3","extra_leg_3",[0,3,0], [cube([17,2,1],[2,2,2],(40,48))])]
    elif e == "mimic":
        a += [
          part(p+"split_face_l","head",[-1,-3,-2], [cube([-2.8,-4,-3.3],[1.8,3.4,1.2],(0,48))]),
          part(p+"split_face_r","head",[1,-3,-2], [cube([1,-4,-3.3],[1.8,3.4,1.2],(12,48))]),
          part(p+"inner_teeth","jaw",[0,.4,-1], [cube([-2.1,.2,-3.6],[.6,1.5,.7],(24,48)),cube([-1,.2,-3.8],[.6,1.5,.7],(24,48)),cube([.1,.2,-3.8],[.6,1.5,.7],(24,48)),cube([1.2,.2,-3.6],[.6,1.5,.7],(24,48))]),
          part(p+"false_rib_cage","body",[0,5,-1], [cube([-3.4,4,-3.1],[1,6,1],(32,48)),cube([2.4,4,-3.1],[1,6,1],(32,48))]),
          part(p+"wrist_tendrils_l","left_arm",[0,14,-1], [cube([6.8,13,-2.4],[.6,4,.6],(40,48)),cube([7.7,13,-2.4],[.6,3,.6],(40,48))]),
          part(p+"wrist_tendrils_r","right_arm",[0,14,-1], [cube([-7.4,13,-2.4],[.6,4,.6],(40,48)),cube([-8.3,13,-2.4],[.6,3,.6],(40,48))]),
          part(p+"heel_spurs_l","left_leg",[0,24,0], [cube([.2,23,1.4],[2.5,3,1.4],(48,48))]),
          part(p+"heel_spurs_r","right_leg",[0,24,0], [cube([-2.7,23,1.4],[2.5,3,1.4],(48,48))])]
    elif e == "death":
        a += [
          part(p+"hood_shadow","head",[0,-6,0], [cube([-4.4,-7,-3.8],[8.8,2,7.6],(0,48))]),
          part(p+"nasal_cavity","head",[0,-2,-3], [cube([-.65,-3,-4.5],[1.3,2.2,.8],(12,48))]),
          part(p+"jaw_teeth","jaw",[0,.5,-1], [cube([-2.6,.3,-3.5],[.7,1.7,.7],(24,48)),cube([-1.1,.3,-3.7],[.7,1.7,.7],(24,48)),cube([.4,.3,-3.7],[.7,1.7,.7],(24,48)),cube([1.9,.3,-3.5],[.7,1.7,.7],(24,48))]),
          part(p+"rib_arch_l","body",[-2,6,-1], [cube([-4.8,5,-3.6],[1.2,8,1],(32,48)),cube([-3.8,5,-3.6],[1.2,8,1],(32,48))]),
          part(p+"rib_arch_r","body",[2,6,-1], [cube([2.6,5,-3.6],[1.2,8,1],(32,48)),cube([3.6,5,-3.6],[1.2,8,1],(32,48))]),
          part(p+"bone_sickle_l","left_arm",[0,18,-1], [cube([6.4,17,-3],[1.1,4,1.1],(40,48)),cube([7.2,19,-3],[1,1.2,1.1],(40,48))]),
          part(p+"bone_sickle_r","right_arm",[0,18,-1], [cube([-7.5,17,-3],[1.1,4,1.1],(40,48)),cube([-8.3,19,-3],[1,1.2,1.1],(40,48))]),
          part(p+"robe_tails","body",[0,13,1], [cube([-5.5,13,1],[2,7,1.5],(48,48)),cube([3.5,13,1],[2,7,1.5],(48,48))])]
    if e in ("stalker","death","nightmare_false_survivor"):
        a.append(part(p+"spinal_cable","spine",[0,4,0], [cube([-.45,3,1.5],[.9,8,.9])]))
    if e in ("hunter","nightmare_hound"):
        a.append(part(p+"split_nose","head",[0,-2,-3.4], [cube([-.35,-2.4,-4.5],[.7,.8,.8])]))
    if e in ("burrower","cave_jar"):
        a.append(part(p+"shell_ribs","body",[0,2,0], [cube([-5,2,-4],[1,3,8]),cube([4,2,-4],[1,3,8])]))
    if e in ("observer","nightmare_watcher"):
        a.append(part(p+"optic_stalk","head",[0,-5,-1], [cube([-.35,-8,-1.4],[.7,3,.7])]))
    if e in ("colossus","almighty","nightmare_wardened"):
        a.append(part(p+"sternum_keel","body",[0,3,-1], [cube([-1.4,3,-2],[2.8,8,1.2])]))
    if e in ("null","fear","null_apostle","nightmare_unbound"):
        a += [part(p+"rib_l","body",[-2,2,0], [cube([-3,2,-1],[1,6,2])]),
              part(p+"rib_r","body",[2,2,0], [cube([2,2,-1],[1,6,2])])]
    surface_details = {
        "null": [part(p+"void_shoulder_spines","body",[-4,2,1],[cube([-5.2,1,1],[1.1,4,1.1],(40,48))]),part(p+"void_pelvis_ribs","body",[4,12,1],[cube([3.4,11,1],[1,5,1],(48,48)),cube([4.3,13,1],[1,4,1],(48,48))])],
        "fear": [part(p+"fracture_spikes_l","head",[-3,-4,1],[cube([-4.6,-6,1],[1,3,1],(40,48)),cube([-5.3,-5,1],[1,2,1],(48,48))]),part(p+"fracture_spikes_r","head",[3,-4,1],[cube([3.6,-6,1],[1,3,1],(40,48)),cube([4.3,-5,1],[1,2,1],(48,48))])],
        "death": [part(p+"mantle_tatter_l","body",[-4,14,1],[cube([-5.1,14,1],[1.2,5,1],(40,48)),cube([-5.8,17,1],[.8,4,1],(48,48))]),part(p+"mantle_tatter_r","body",[4,14,1],[cube([3.9,14,1],[1.2,6,1],(40,48)),cube([4.9,18,1],[.8,3,1],(48,48))])],
        "almighty": [part(p+"divine_back_ribs","body",[0,8,3],[cube([-4,6,3],[1,7,1],(40,48)),cube([3,6,3],[1,7,1],(48,48))]),part(p+"halo_fins_l","head",[-4,-7,1],[cube([-5,-9,1],[1,3,1],(40,48)),cube([-6,-8,1],[1,2,1],(48,48))])],
        "null_apostle": [part(p+"reliquary_chain_l","body",[-3,3,-3],[cube([-3.5,3,-3.5],[.6,7,.6],(40,48)),cube([-4,9,-3.5],[1.2,.7,.6],(48,48))]),part(p+"reliquary_chain_r","body",[3,3,-3],[cube([2.9,3,-3.5],[.6,7,.6],(40,48)),cube([2.4,9,-3.5],[1.2,.7,.6],(48,48))])],
        "cave_jar": [part(p+"shell_hook_l","body",[-4,5,3],[cube([-5,4,3],[1.2,4,2],(40,48))]),part(p+"shell_hook_r","body",[4,5,3],[cube([3.8,4,3],[1.2,4,2],(48,48))])],
        "stalker": [part(p+"scapula_spur_l","body",[-4,1,2],[cube([-5.2,1,2],[1.2,4,1.2],(40,48)),cube([-5.8,3,2],[1,2,1],(48,48))]),part(p+"scapula_spur_r","body",[4,1,2],[cube([4,1,2],[1.2,4,1.2],(40,48)),cube([4.8,3,2],[1,2,1],(48,48))])],
        "observer": [part(p+"parietal_eye_l","head",[-3,-6,1],[cube([-3.8,-6.5,.8],[1.4,1.4,.7],(40,48))]),part(p+"parietal_eye_r","head",[3,-6,1],[cube([2.4,-6.5,.8],[1.4,1.4,.7],(48,48))])],
        "hunter": [part(p+"collar_ridge_l","body",[-3,1,1],[cube([-4,1,1],[1.5,4,1.2],(40,48))]),part(p+"collar_ridge_r","body",[3,1,1],[cube([2.5,1,1],[1.5,4,1.2],(48,48))])],
        "burrower": [part(p+"carapace_keel","body",[0,6,3],[cube([-1.2,5,3],[2.4,5,1.4],(40,48))]),part(p+"mandible_inner_l","head",[-2,-1,-3],[cube([-2.8,-1.5,-5],[.7,2,1.2],(48,48))])],
        "mimic": [part(p+"false_jaw_tine_l","jaw",[-2,1,-2],[cube([-2.8,1,-3],[.6,2,.8],(40,48))]),part(p+"false_jaw_tine_r","jaw",[2,1,-2],[cube([2.2,1,-3],[.6,2,.8],(48,48))])],
        "stillborn_statue": [part(p+"stone_crack_l","body",[-3,6,-2],[cube([-3.8,5,-3],[.8,4,.8],(40,48))]),part(p+"stone_crack_r","body",[3,7,-2],[cube([3,6,-3],[.8,5,.8],(48,48))])],
        "agitated_one": [part(p+"shoulder_splinter_l","left_arm",[0,3,0],[cube([5,2,-2],[1.2,4,1.2],(40,48))]),part(p+"shoulder_splinter_r","right_arm",[0,3,0],[cube([-6.2,2,-2],[1.2,4,1.2],(48,48))])],
        "lurker": [part(p+"dorsal_knot_l","body",[-3,1,3],[cube([-4.1,1,3],[1.4,4,2],(40,48))]),part(p+"dorsal_knot_r","body",[3,1,3],[cube([2.7,1,3],[1.4,4,2],(48,48))])],
        "howler": [part(p+"throat_rib_l","body",[-2,7,-3],[cube([-3.2,6,-4],[.9,4,.9],(40,48))]),part(p+"throat_rib_r","body",[2,7,-3],[cube([2.3,6,-4],[.9,4,.9],(48,48))])],
        "dredge": [part(p+"gill_needles_l","body",[-5,5,-1],[cube([-6.5,5,-1.7],[.7,4,1.4],(40,48)),cube([-7,7,-1.4],[.7,3,1],(48,48))]),part(p+"gill_needles_r","body",[5,5,-1],[cube([5.8,5,-1.7],[.7,4,1.4],(40,48)),cube([6.3,7,-1.4],[.7,3,1],(48,48))])],
        "pilgrim": [part(p+"shroud_tatter_l","body",[-4,12,1],[cube([-5.2,12,1],[.8,7,1],(40,48)),cube([-5.6,17,1],[.8,4,1],(48,48))]),part(p+"shroud_tatter_r","body",[4,12,1],[cube([4.4,12,1],[.8,8,1],(40,48)),cube([5,18,1],[.8,3,1],(48,48))])],
        "ceiling_dweller": [part(p+"abdomen_spine_l","body",[-3,7,3],[cube([-4,6,3],[.9,5,1],(40,48))]),part(p+"abdomen_spine_r","body",[3,7,3],[cube([3.1,6,3],[.9,5,1],(48,48))])],
        "colossus": [part(p+"siege_crest_l","body",[-5,3,3],[cube([-7,2,3],[2,6,2],(40,48))]),part(p+"siege_crest_r","body",[5,3,3],[cube([5,2,3],[2,6,2],(48,48))])],
        "nightmare_watcher": [part(p+"optic_feeler_l","head",[-3,-7,0],[cube([-3.8,-10,0],[.7,3,.7],(40,48))]),part(p+"optic_feeler_r","head",[3,-7,0],[cube([3.1,-10,0],[.7,3,.7],(48,48))])],
        "nightmare_hound": [part(p+"neck_mane_spine_l","body",[-3,1,2],[cube([-4.3,1,2],[1.2,5,1.2],(40,48))]),part(p+"neck_mane_spine_r","body",[3,1,2],[cube([3.1,1,2],[1.2,5,1.2],(48,48))])],
        "nightmare_wardened": [part(p+"helm_crown_spike_l","head",[-3,-7,0],[cube([-4,-10,0],[1.2,3,1.2],(40,48))]),part(p+"helm_crown_spike_r","head",[3,-7,0],[cube([2.8,-10,0],[1.2,3,1.2],(48,48))])],
        "nightmare_false_survivor": [part(p+"mask_split_seam_l","head",[-2,-3,-3],[cube([-2.5,-4,-4],[.6,4,.7],(40,48))]),part(p+"mask_split_seam_r","head",[2,-3,-3],[cube([1.9,-4,-4],[.6,4,.7],(48,48))])],
        "nightmare_unbound": [part(p+"mutant_spine_l","body",[-4,4,2],[cube([-5.5,3,2],[1.2,6,1.2],(40,48))]),part(p+"mutant_spine_r","body",[4,4,2],[cube([4.3,3,2],[1.2,6,1.2],(48,48))])]
    }
    a.extend(surface_details.get(e, []))
    return a

def sculpt(e, rig):
    prefix = "anatomy_" + e + "_"
    by_name = {b["name"]: b for b in rig["bones"]}
    def bounds(name):
        cubes = by_name[name].get("cubes", [])
        if not cubes:
            raise SystemExit("Missing geometry for " + name + " in " + e)
        return (
            min(c["origin"][0] for c in cubes),
            min(c["origin"][1] for c in cubes),
            min(c["origin"][2] for c in cubes),
            max(c["origin"][0] + c["size"][0] for c in cubes),
            max(c["origin"][1] + c["size"][1] for c in cubes),
            max(c["origin"][2] + c["size"][2] for c in cubes)
        )
    def overlay(name, parent, box, uv):
        x0, y0, z0, x1, y1, z1 = box
        size = [round(x1-x0, 4), round(y1-y0, 4), round(z1-z0, 4)]
        if min(size) <= 0:
            raise SystemExit("Invalid sculpted geometry for " + e + ": " + name)
        pivot = [round((x0+x1)/2, 4), round((y0+y1)/2, 4), round((z0+z1)/2, 4)]
        return part(prefix+name, parent, pivot, [cube([round(x0,4),round(y0,4),round(z0,4)], size, uv)])
    body = bounds("body")
    head = bounds("head")
    family = FAMILY[e]
    width = body[3]-body[0]
    height = body[4]-body[1]
    depth = body[5]-body[2]
    scale = {"humanoid":1.0,"predator":1.12,"arthropod":1.08,"heavy":1.24,"eldritch":0.92}[family]
    center = (body[0]+body[3])/2
    front = body[2]
    rear = body[5]
    additions = [
        overlay("pectoral_l","body",(center-width*.47,body[1]+height*.17,front-.52,center-width*.025,body[1]+height*.59,front+.12),(0,40)),
        overlay("pectoral_r","body",(center+width*.025,body[1]+height*.17,front-.52,center+width*.47,body[1]+height*.59,front+.12),(28,40)),
        overlay("abdominal_keel","body",(center-width*.28,body[1]+height*.48,front-.48,center+width*.28,body[1]+height*.94,front+.08),(0,40)),
        overlay("dorsal_plate","body",(center-width*.36,body[1]+height*.20,rear-.08,center+width*.36,body[1]+height*.76,rear+.58),(28,40))
    ]
    for side, arm_name in (("l","left_arm"),("r","right_arm")):
        x0,y0,z0,x1,y1,z1 = bounds(arm_name)
        w=x1-x0
        h=y1-y0
        d=z1-z0
        additions.append(overlay("upper_arm_"+side,arm_name,(x0-w*.13,y0+h*.12,z0-d*.12,x1+w*.13,y0+h*.53,z1+d*.12),(0,40)))
        additions.append(overlay("forearm_"+side,arm_name,(x0-w*.20,y0+h*.52,z0-d*.18,x1+w*.20,y0+h*.88,z1+d*.18),(28,40)))
    for side, leg_name in (("l","left_leg"),("r","right_leg")):
        x0,y0,z0,x1,y1,z1 = bounds(leg_name)
        w=x1-x0
        h=y1-y0
        d=z1-z0
        additions.append(overlay("thigh_"+side,leg_name,(x0-w*.15,y0+h*.04,z0-d*.12,x1+w*.15,y0+h*.49,z1+d*.12),(0,56)))
        additions.append(overlay("shin_"+side,leg_name,(x0-w*.10,y0+h*.49,z0-d*.10,x1+w*.10,y0+h*.88,z1+d*.10),(28,40)))
        additions.append(overlay("talon_boot_"+side,leg_name,(x0-w*.18,y0+h*.82,z0-1.0,x1+w*.18,y1,z1+.2),(44,40)))
    rib_y0 = body[1] + height * .24
    rib_y1 = body[1] + height * .78
    additions.extend([
        overlay("lateral_rib_shell_l","body",(center-width*.49,rib_y0,front-.34,center-width*.24,rib_y1,rear+.12),(0,40)),
        overlay("lateral_rib_shell_r","body",(center+width*.24,rib_y0,front-.34,center+width*.49,rib_y1,rear+.12),(16,40)),
        overlay("sternum_keel","body",(center-width*.13,body[1]+height*.18,front-.9,center+width*.13,body[1]+height*.84,front-.34),(32,40)),
        overlay("dorsal_lumbar_shell","body",(center-width*.25,body[1]+height*.34,rear-.28,center+width*.25,body[1]+height*.82,rear+.32),(48,40)),
        overlay("pelvic_front_shell","body",(center-width*.32,body[1]+height*.72,front-.68,center+width*.32,body[1]+height*.96,front+.12),(0,48))
    ])
    for side, arm_name in (("l","left_arm"),("r","right_arm")):
        x0,y0,z0,x1,y1,z1 = bounds(arm_name)
        arm_width = x1-x0
        arm_height = y1-y0
        arm_depth = z1-z0
        elbow_y = y0 + arm_height * .58
        wrist_y = y0 + arm_height * .88
        elbow_half = max(.38, arm_height * .075) * scale
        wrist_half = max(.3, arm_height * .06) * scale
        additions.append(overlay("elbow_joint_"+side,arm_name,
            (x0-arm_width*.12,elbow_y-elbow_half,z0-arm_depth*.14,
             x1+arm_width*.12,elbow_y+elbow_half,z1+arm_depth*.14),(16,48)))
        additions.append(overlay("wrist_armor_"+side,arm_name,
            (x0-arm_width*.16,wrist_y-wrist_half,z0-arm_depth*.18,
             x1+arm_width*.16,min(y1,wrist_y+wrist_half),z1+arm_depth*.18),(32,48)))
    for side, leg_name in (("l","left_leg"),("r","right_leg")):
        x0,y0,z0,x1,y1,z1 = bounds(leg_name)
        leg_width = x1-x0
        leg_height = y1-y0
        leg_depth = z1-z0
        knee_y = y0 + leg_height * .4
        knee_half = max(.35, leg_height * .085) * scale
        additions.append(overlay("knee_armor_"+side,leg_name,
            (x0-leg_width*.14,knee_y-knee_half,z0-leg_depth*.18,
             x1+leg_width*.14,knee_y+knee_half,z1+leg_depth*.18),(48,48)))
    hx0,hy0,hz0,hx1,hy1,hz1=head
    hw=hx1-hx0
    hh=hy1-hy0
    hd=hz1-hz0
    additions.append(overlay("cheek_l","head",(hx0-hw*.04,hy0+hh*.28,hz0-.34,hx0+hw*.28,hy0+hh*.72,hz0+.22),(44,40)))
    additions.append(overlay("cheek_r","head",(hx1-hw*.28,hy0+hh*.28,hz0-.34,hx1+hw*.04,hy0+hh*.72,hz0+.22),(44,40)))
    if e == "stalker":
        additions.extend([
            overlay("hunched_mantle","body",(center-width*.70,body[1]-.4,front-.65,center+width*.70,body[1]+height*.42,front+.25),(0,40)),
            overlay("pelvic_mass","body",(center-width*.48,body[1]+height*.68,front-.35,center+width*.48,body[4]+.4,rear+.25),(28,40)),
            overlay("spinal_ridge","body",(center-.65,body[1]+height*.08,rear+.35,center+.65,body[4]-.3,rear+1.15),(0,56)),
            overlay("hook_l","left_arm",(bounds("left_arm")[0]-1.0,bounds("left_arm")[4]-.5,bounds("left_arm")[2]-.5,bounds("left_arm")[3]+.9,bounds("left_arm")[4]+3.2,bounds("left_arm")[5]+.5),(44,40)),
            overlay("hook_r","right_arm",(bounds("right_arm")[0]-1.0,bounds("right_arm")[4]-.5,bounds("right_arm")[2]-.5,bounds("right_arm")[3]+.9,bounds("right_arm")[4]+3.8,bounds("right_arm")[5]+.5),(44,48))
        ])
    boss_shapes = {
        "almighty": [
            overlay("divine_shoulder_span_l","left_arm",(center-width*.92,body[1]+height*.18,front-.8,center-width*.38,body[1]+height*.76,rear+.6),(0,56)),
            overlay("divine_shoulder_span_r","right_arm",(center+width*.38,body[1]+height*.18,front-.8,center+width*.92,body[1]+height*.76,rear+.6),(32,56)),
            overlay("floating_crown_mass","head",(hx0-hw*.38,hy0-hh*.34,hz0-hd*.12,hx1+hw*.38,hy1+hh*.10,hz1+hd*.12),(0,48))
        ],
        "colossus": [
            overlay("colossus_torso_mass","body",(center-width*.72,body[1]-.8,front-.9,center+width*.72,body[4]+.6,rear+.9),(0,48)),
            overlay("colossus_forearm_mass_l","left_arm",(bounds("left_arm")[0]-2,bounds("left_arm")[1],bounds("left_arm")[2]-.8,bounds("left_arm")[3]+2,bounds("left_arm")[4],bounds("left_arm")[5]+.8),(0,48)),
            overlay("colossus_forearm_mass_r","right_arm",(bounds("right_arm")[0]-2,bounds("right_arm")[1],bounds("right_arm")[2]-.8,bounds("right_arm")[3]+2,bounds("right_arm")[4],bounds("right_arm")[5]+.8),(32,48))
        ],
        "fear": [
            overlay("fear_spread_mantle","body",(center-width*.92,body[1]+height*.06,rear-.5,center+width*.92,body[1]+height*.70,rear+1.3),(0,48)),
            overlay("fear_skull_extension","head",(hx0-hw*.28,hy0-hh*.30,hz0-.5,hx1+hw*.28,hy1+hh*.12,hz1+.5),(32,48))
        ],
        "null": [
            overlay("null_void_cowl","head",(hx0-hw*.34,hy0-hh*.18,hz0-.5,hx1+hw*.34,hy1+hh*.12,hz1+.8),(0,48)),
            overlay("null_shroud_mass","body",(center-width*.66,body[1]+height*.08,front-.4,center+width*.66,body[4]+height*.18,rear+.8),(32,48))
        ],
        "null_apostle": [
            overlay("apostle_reliquary_mass","body",(center-width*.62,body[1]+height*.12,front-.9,center+width*.62,body[4]+height*.12,rear+.6),(0,48)),
            overlay("apostle_crown_mass","head",(hx0-hw*.32,hy0-hh*.38,hz0-.4,hx1+hw*.32,hy1+hh*.08,hz1+.6),(32,48))
        ],
        "nightmare_unbound": [
            overlay("unbound_mutation_mass","body",(center-width*.78,body[1]-.5,front-.8,center+width*.78,body[4]+height*.18,rear+1.4),(0,48)),
            overlay("unbound_skull_mass","head",(hx0-hw*.42,hy0-hh*.36,hz0-.8,hx1+hw*.42,hy1+hh*.15,hz1+.8),(32,48))
        ],
        "nightmare_wardened": [
            overlay("warden_bulwark_torso","body",(center-width*.76,body[1]-.5,front-.9,center+width*.76,body[4]+.4,rear+.8),(0,48)),
            overlay("warden_shield_l","left_arm",(bounds("left_arm")[0]-2.5,bounds("left_arm")[1]-1,bounds("left_arm")[2]-.9,bounds("left_arm")[3]+2,bounds("left_arm")[4]+1,bounds("left_arm")[5]+.9),(32,48)),
            overlay("warden_shield_r","right_arm",(bounds("right_arm")[0]-2.5,bounds("right_arm")[1]-1,bounds("right_arm")[2]-.9,bounds("right_arm")[3]+2,bounds("right_arm")[4]+1,bounds("right_arm")[5]+.9),(0,48))
        ],
        "nightmare_watcher": [
            overlay("watcher_eye_crown","head",(hx0-hw*.48,hy0-hh*.22,hz0-.6,hx1+hw*.48,hy1+hh*.24,hz1+.8),(0,48)),
            overlay("watcher_spread_shroud","body",(center-width*.86,body[1]+height*.06,rear-.4,center+width*.86,body[4]+height*.12,rear+1.4),(32,48))
        ]
    }
    additions.extend(boss_shapes.get(e, []))
    return additions

MOTION = {
    "null": (22, -8, 18, 36, 24, 24, 70, 1.2),
    "fear": (12, -11, 26, 22, 12, 34, 54, 0.7),
    "death": (18, 12, 9, 30, 18, 26, 62, 1.1),
    "almighty": (14, -16, 8, 44, 14, 12, 82, 2.0),
    "null_apostle": (17, -7, 16, 32, 17, 22, 66, 1.0),
    "cave_jar": (28, 22, 8, 25, 32, 10, 78, 0.5),
    "stalker": (20, 24, 13, 42, 19, 30, 72, 0.8),
    "observer": (10, -4, 22, 18, 8, 38, 26, 0.6),
    "hunter": (30, 28, 10, 48, 38, 24, 78, 0.8),
    "burrower": (34, 32, 7, 52, 40, 16, 86, 0.7),
    "mimic": (18, 4, 20, 38, 18, 31, 82, 0.9),
    "stillborn_statue": (9, 5, 5, 30, 12, 18, 38, 1.4),
    "agitated_one": (27, 20, 24, 52, 28, 28, 84, 1.0),
    "lurker": (17, 30, 16, 34, 20, 22, 76, 0.6),
    "howler": (24, 19, 14, 43, 30, 25, 88, 1.0),
    "dredge": (25, 26, 21, 45, 33, 29, 92, 0.6),
    "pilgrim": (13, 8, 7, 21, 14, 18, 56, 0.8),
    "ceiling_dweller": (31, 35, 28, 46, 42, 34, 80, 0.5),
    "colossus": (10, -12, 5, 38, 12, 10, 52, 2.6),
    "nightmare_watcher": (15, -5, 24, 28, 12, 42, 40, 0.8),
    "nightmare_hound": (32, 31, 12, 54, 42, 26, 86, 0.7),
    "nightmare_wardened": (12, -13, 6, 40, 15, 12, 58, 2.1),
    "nightmare_false_survivor": (19, 6, 18, 35, 17, 32, 74, 0.8),
    "nightmare_unbound": (29, -8, 30, 58, 26, 40, 96, 1.2)
}

def enhance_motion(entity, action, clip, additions, rig_bones):
    stride, lean, twist, arm, leg, head, jaw, bob = MOTION[entity]
    duration = float(clip.get("animation_length", 1.0))
    bones = clip.setdefault("bones", {})
    profile_seed = sum(ord(char) for char in entity) % 13
    phase_offset = profile_seed * 0.11
    if action == "idle":
        ratios = (0.0, 0.14, 0.32, 0.49, 0.68, 0.86, 1.0)
        body_pitch = (0, -lean*.12, lean*.08, lean*.2, -lean*.08, lean*.1, 0)
        body_roll = (0, twist*.18, -twist*.25, twist*.12, -twist*.1, twist*.18, 0)
        body_pos = ((0,0,0),(0,-bob*.22,0),(0,-bob*.08,0),(0,bob*.12,0),(0,-bob*.16,0),(0,-bob*.05,0),(0,0,0))
        head_pitch = (0, head*.08, -head*.12, head*.18, -head*.07, head*.12, 0)
        head_yaw = (0, head*.45, -head*.6, head*.28, -head*.32, head*.2, 0)
        left_arm = (arm*.16, arm*.24, arm*.11, arm*.28, arm*.14, arm*.2, arm*.16)
        right_arm = (arm*.12, arm*.17, arm*.26, arm*.1, arm*.2, arm*.13, arm*.12)
        left_leg = (leg*.05, leg*.12, leg*.04, leg*.08, leg*.03, leg*.07, leg*.05)
        right_leg = (leg*.08, leg*.03, leg*.09, leg*.04, leg*.1, leg*.05, leg*.08)
        jaw_track = (0, jaw*.025, 0, jaw*.07, jaw*.015, jaw*.045, 0)
    elif action == "alert":
        ratios = (0.0, 0.14, 0.29, 0.43, 0.57, 0.79, 1.0)
        body_pitch = (0, lean*.12, -lean*.08, lean*.3, lean*.06, -lean*.04, 0)
        body_roll = (0, twist*.12, -twist*.18, twist*.22, -twist*.12, twist*.08, 0)
        body_pos = ((0,0,0),(0,-bob*.08,0),(0,bob*.04,0),(0,-bob*.12,0),(0,bob*.06,0),(0,-bob*.03,0),(0,0,0))
        head_pitch = (0, -head*.12, head*.25, -head*.18, head*.12, head*.08, 0)
        head_yaw = (0, head*.38, -head*.24, head*.45, -head*.35, head*.16, 0)
        left_arm = (arm*.12, arm*.16, arm*.22, arm*.18, arm*.13, arm*.17, arm*.12)
        right_arm = (arm*.11, arm*.2, arm*.14, arm*.24, arm*.1, arm*.16, arm*.11)
        left_leg = (leg*.02, leg*.03, leg*.05, leg*.02, leg*.04, leg*.02, leg*.02)
        right_leg = (leg*.02, leg*.04, leg*.02, leg*.05, leg*.02, leg*.03, leg*.02)
        jaw_track = (0, jaw*.035, jaw*.02, jaw*.065, jaw*.015, jaw*.04, 0)
    elif action in ("walk", "sprint"):
        ratios = (0.0, 0.14, 0.29, 0.43, 0.57, 0.79, 1.0)
        pace = 1.0 if action == "walk" else 1.48
        s = stride * pace
        a = arm * pace
        l = leg * pace
        gait_phase = profile_seed * (math.pi / 39.0)
        gait = tuple(math.sin(2.0 * math.pi * i / 6.0 + gait_phase) for i in range(7))
        bounce = tuple(.5 - .5 * math.cos(4.0 * math.pi * i / 6.0 + gait_phase*.5) for i in range(7))
        body_pitch = tuple(lean*pace + v*7.0*pace for v in (0.12, -.08, .1, -.12, .12, -.04, .12))
        body_roll = tuple(twist*v*.48 for v in gait)
        body_pos = tuple((0, -bob*v*(1.25 if action == "sprint" else .72), 0) for v in bounce)
        head_pitch = tuple(-lean*.34 - v*head*.12 for v in (0, .25, -.15, .35, -.1, .18, 0))
        head_yaw = tuple(-twist*v*.22 for v in gait)
        crawler = entity in ("burrower","dredge","ceiling_dweller","nightmare_hound","lurker","cave_jar")
        if crawler:
            left_arm = tuple(-a*.9 + v*a*.65 for v in gait)
            right_arm = tuple(-a*.75 - v*a*.72 for v in gait)
            left_leg = tuple(l*v*.55 for v in gait)
            right_leg = tuple(-l*v*.58 for v in gait)
        else:
            left_arm = tuple(-a*v*.72 for v in gait)
            right_arm = tuple(a*v*.76 for v in gait)
            left_leg = tuple(l*v*.78 for v in gait)
            right_leg = tuple(-l*v*.82 for v in gait)
        jaw_track = tuple(jaw*(.025 + .018*abs(v)) for v in gait)
    elif action == "attack":
        ratios = (0.0, 0.13, 0.29, 0.43, 0.56, 0.78, 1.0)
        heavy = entity in ("almighty","colossus","stillborn_statue","nightmare_wardened")
        bite = entity in ("hunter","burrower","cave_jar","howler","dredge","nightmare_hound","mimic","nightmare_unbound")
        body_pitch = (0, -lean*.45, lean*.92, lean*.42, -lean*.34, lean*.16, 0)
        body_roll = (0, -twist*.4, twist*.62, -twist*.24, twist*.18, -twist*.08, 0)
        body_pos = ((0,0,0),(0,-bob*.45,0),(0,bob*.28,0),(0,-bob*.7,0),(0,bob*.32,0),(0,-bob*.08,0),(0,0,0))
        head_pitch = (0, head*.36, -head*.8, head*.34, -head*.24, head*.1, 0)
        head_yaw = (0, -twist*.22, twist*.55, -twist*.18, twist*.12, 0, 0)
        if heavy:
            left_arm = (0, -arm*.72, -arm*1.22, arm*.9, arm*.45, arm*.12, 0)
            right_arm = (0, -arm*.78, -arm*1.18, arm*.82, arm*.39, arm*.1, 0)
        elif bite:
            left_arm = (0, -arm*.18, -arm*.75, -arm*1.12, -arm*.28, arm*.08, 0)
            right_arm = (0, -arm*.14, -arm*.68, -arm*1.02, -arm*.24, arm*.06, 0)
        else:
            left_arm = (0, -arm*.42, -arm*1.2, arm*.48, arm*.18, -arm*.08, 0)
            right_arm = (0, -arm*.18, -arm*.62, arm*1.06, arm*.34, -arm*.04, 0)
        left_leg = (0, leg*.12, -leg*.28, leg*.42, -leg*.12, 0, 0)
        right_leg = (0, -leg*.1, leg*.22, -leg*.36, leg*.14, 0, 0)
        jaw_track = (0, jaw*.12, jaw, jaw*.68, jaw*.22, jaw*.08, 0)
    else:
        ratios = (0.0, 0.1, 0.25, 0.43, 0.66, 0.84, 1.0)
        body_pitch = (0, -lean*.35, lean*.8, lean*1.15, lean*.55, lean*.24, lean*.2)
        body_roll = (0, twist*.18, -twist*.6, twist*.85, -twist*.24, twist*.12, twist*.1)
        body_pos = ((0,0,0),(0,-bob*.3,0),(0,-bob*.55,0),(0,-bob*1.2,0),(0,-bob*1.35,0),(0,-bob*1.38,0),(0,-bob*1.4,0))
        head_pitch = (0, head*.25, -head*.65, head*.72, head*.48, head*.34, head*.32)
        head_yaw = (0, twist*.3, -twist*.65, twist*.95, -twist*.32, twist*.12, twist*.1)
        left_arm = (0, -arm*.25, -arm*.86, arm*.42, arm*.18, arm*.1, arm*.08)
        right_arm = (0, arm*.12, -arm*.72, arm*.5, -arm*.26, arm*.08, arm*.06)
        left_leg = (0, leg*.12, -leg*.36, leg*.52, leg*.16, leg*.08, leg*.06)
        right_leg = (0, -leg*.08, leg*.28, -leg*.45, leg*.12, leg*.05, leg*.04)
        jaw_track = (0, jaw*.25, jaw*.7, jaw*.18, jaw*.5, jaw*.08, 0)

    def write(bone, channel, values):
        if len(values) != len(ratios):
            return
        bones.setdefault(bone, {})[channel] = {
            str(round(duration * ratio, 3)): list(value) if isinstance(value, tuple) else [float(value), 0, 0]
            for ratio, value in zip(ratios, values)
        }

    write("body", "rotation", tuple((body_pitch[i], 0, body_roll[i]) for i in range(len(ratios))))
    write("body", "position", body_pos)
    write("head", "rotation", tuple((head_pitch[i], head_yaw[i], twist*.08*((i%2)*2-1)) for i in range(len(ratios))))
    write("left_arm", "rotation", tuple((left_arm[i], 0, -arm*.16) for i in range(len(ratios))))
    write("right_arm", "rotation", tuple((right_arm[i], 0, arm*.16) for i in range(len(ratios))))
    write("left_leg", "rotation", tuple((left_leg[i], 0, 0) for i in range(len(ratios))))
    write("right_leg", "rotation", tuple((right_leg[i], 0, 0) for i in range(len(ratios))))
    write("jaw", "rotation", tuple((jaw_track[i], 0, 0) for i in range(len(ratios))))
    write("spine", "rotation", tuple((body_pitch[i]*.58, 0, body_roll[i]*.7) for i in range(len(ratios))))
    if "tail" in rig_bones:
        tail_amp = stride*.72 if action in ("walk","sprint") else twist*1.5
        tail = tuple((tail_amp*v, 0, tail_amp*.18*((i%2)*2-1)) for i, v in enumerate((-0.15,.4,-.2,.65,-.4,.25,-.15)))
        write("tail", "rotation", tail)

    profile_seed = sum(ord(char) for char in entity) % 13
    for index, name in enumerate(sorted(n for n in rig_bones if n.startswith("extra_leg_"))):
        phase = phase_offset + index * math.pi * .5
        if action == "idle":
            cycle = tuple(math.sin(2.0*math.pi*i/6.0+phase) for i in range(7))
            amplitude = 3.5 + (index % 2) * 1.2
            lift = tuple(max(0.0, math.cos(2.0*math.pi*i/6.0+phase))*.06 for i in range(7))
        elif action == "alert":
            cycle = (0.0,.22,-.16,.3,-.12,.08,0.0)
            amplitude = 6.0 + (index % 2) * 1.5
            lift = (0.0,.015,.01,.025,.01,.015,0.0)
        elif action in ("walk","sprint"):
            cycle = tuple(math.sin(2.0*math.pi*i/6.0+phase) for i in range(7))
            amplitude = (22.0 if action == "walk" else 34.0) * (1.0 + index*.035)
            lift = tuple(max(0.0, math.cos(2.0*math.pi*i/6.0+phase))*(.18 if action == "walk" else .28) for i in range(7))
        elif action == "attack":
            cycle = (0.0,.18,1.0,-.48,-.22,.06,0.0)
            amplitude = 24.0 + index*1.5
            lift = (0.0,.04,.18,.28,.12,.02,0.0)
        else:
            cycle = (0.0,.08,.28,.72,.96,1.0,1.0)
            amplitude = 18.0 + index
            lift = (0.0,.02,.04,.1,.14,.16,.16)
        write(name, "rotation", tuple((amplitude*cycle[i], 0, amplitude*.22*math.sin(phase+i*.8)) for i in range(7)))
        write(name, "position", tuple((0, lift[i], amplitude*.002*cycle[i]) for i in range(7)))
    for index, name in enumerate(("left_tendril","right_tendril")):
        if name not in rig_bones:
            continue
        side = -1.0 if index == 0 else 1.0
        if action == "idle":
            wave = tuple(math.sin(2.0*math.pi*i/6.0+phase_offset+side*.7) for i in range(7))
            amplitude = 5.5
        elif action == "alert":
            wave = (0.0,.35,-.28,.52,-.22,.12,0.0)
            amplitude = 8.0
        elif action in ("walk","sprint"):
            wave = tuple(math.sin(2.0*math.pi*i/6.0+phase_offset+side*.7) for i in range(7))
            amplitude = 11.0 if action == "walk" else 18.0
        elif action == "attack":
            wave = (0.0,-.25,-1.0,.72,.3,-.08,0.0)
            amplitude = 28.0
        else:
            wave = (0.0,.12,.42,.9,1.0,1.0,1.0)
            amplitude = 22.0
        write(name, "rotation", tuple((wave[i]*amplitude, side*wave[i]*3.5, side*amplitude*.16) for i in range(7)))
        write(name, "position", tuple((0,wave[i]*.035,side*wave[i]*.02) for i in range(7)))
    for part in additions:
        name = part["name"]
        local = name.lower()
        side = -1 if any(token in local for token in ("left","_l","_0","_2")) else 1
        detail = 1.0 + profile_seed*.025
        if any(token in local for token in ("eye","lens","optic")):
            values = (0, -22*side, 17*side, -12*side, 24*side, -7*side, 0)
        elif action == "alert":
            amp = (8.0 if any(token in local for token in ("eye","optic","tendril","cord","cable","tail","robe","sac","gill","mantle","hood")) else 4.2) * detail
            values = (0, amp*.45*side, -amp*.7*side, amp*.82*side, -amp*.4*side, amp*.22*side, 0)
        elif action == "idle":
            amp = (5.5 if any(token in local for token in ("tendril","cord","cable","tail","robe","sac","gill","mantle","hood")) else 2.1) * detail
            values = (0, amp*side, -amp*.55, amp*.82*side, -amp*.35, amp*.42*side, 0)
        elif action in ("walk","sprint"):
            amp = (12 if action == "walk" else 20) * detail
            if any(token in local for token in ("finger","claw","hook","tarsus","blade","sickle","spur")):
                amp *= 1.2
            if any(token in local for token in ("tail","gill","tendril","robe","sac","mantle")):
                amp *= 1.12
            values = tuple(amp*v*side for v in (-.65,.3,1,-.28,-.9,.4,-.65))
        elif action == "attack":
            amp = (46 if any(token in local for token in ("jaw","fang","tooth","mandible","claw","hook","blade","sickle","gauntlet","finger")) else 30) * detail
            values = (0, -amp*.18*side, -amp*side, amp*.72*side, amp*.25*side, -amp*.1*side, 0)
        else:
            amp = 30*detail
            values = (0, amp*.2*side, -amp*.65*side, amp*side, amp*.42*side, amp*.18*side, amp*.12*side)
        write(name, "rotation", tuple((values[i], twist*.035*((i%2)*2-1), side*twist*.08) for i in range(len(ratios))))
        if any(token in local for token in ("tendril","cord","cable","tail","robe","mantle","sac","gill","feeler")):
            offset = 0.35 if action != "attack" else 0.65
            positions = tuple((0, offset*values[i]*.08, side*values[i]*.025) for i in range(len(ratios)))
            write(name, "position", positions)

def reflect_rig(rig):
    bones = rig["bones"]
    leg_cubes = [c for b in bones if b["name"] in ("left_leg","right_leg") for c in b.get("cubes",[])]
    if not leg_cubes:
        raise SystemExit("Cannot establish foot plane for " + rig["description"]["identifier"])
    floor = max(c["origin"][1]+c["size"][1] for c in leg_cubes)
    for bone in bones:
        if "pivot" in bone:
            bone["pivot"][1] = round(floor-bone["pivot"][1], 5)
        if "rotation" in bone:
            bone["rotation"][0] = -bone["rotation"][0]
            bone["rotation"][2] = -bone["rotation"][2]
        for c in bone.get("cubes",[]):
            c["origin"][1] = round(floor-(c["origin"][1]+c["size"][1]), 5)
    all_cubes = [c for b in bones for c in b.get("cubes",[])]
    low = min(c["origin"][1] for c in all_cubes)
    high = max(c["origin"][1]+c["size"][1] for c in all_cubes)
    rig["description"]["visible_bounds_offset"][1] = round((low+high)/2, 4)
    return floor

def reflect_animations(animations):
    def transform(value, channel):
        if isinstance(value, list) and len(value) >= 3 and all(isinstance(v,(int,float)) for v in value[:3]):
            result = list(value)
            if channel == "rotation":
                result[0] = -result[0]
                result[2] = -result[2]
            elif channel == "position":
                result[1] = -result[1]
            return result
        if isinstance(value, dict):
            return {k:transform(v,channel) if k in ("vector","post","pre") else v for k,v in value.items()}
        return value
    for clip in animations.values():
        for bone in clip.get("bones",{}).values():
            for channel in ("rotation","position"):
                track = bone.get(channel)
                if isinstance(track,dict):
                    for key,value in list(track.items()):
                        track[key] = transform(value,channel)

def enhance_shared_motion(animations, additions_by_entity):
    looping = {"idle","walk","sprint","crawl","crawl_sprint","heavy_walk","hover","stalk_idle","watch_idle","statue_idle","stalk"}
    striking = {"attack","scream","lunge","pounce","reveal","drop","ground_slam","attack_bite","attack_heavy","attack_sweep"}
    descending = {"burrow","emerge"}
    for clip_name, clip in animations.items():
        if any(clip_name.endswith("_"+entity) for entity in IDS):
            continue
        action = clip_name.rsplit(".",1)[-1]
        duration = float(clip.get("animation_length",1))
        if duration <= 0:
            continue
        middle = round(duration*(.38 if action in striking else .62 if action.startswith("death") else .5),3)
        tracks = clip.setdefault("bones",{})
        for entity in IDS:
            seed = sum(ord(char) for char in entity) % 13
            stride, lean, twist, arm, leg, head, jaw, bob = MOTION[entity]
            phase = seed*.19
            for part in additions_by_entity[entity]:
                bone_name = part["name"]
                local = bone_name.lower()
                weight = .34 if any(token in local for token in ("shell","plate","armor","keel","ridge")) else 1.0
                if any(token in local for token in ("tendril","cord","cable","tail","hook","claw","feeler")):
                    weight *= 1.65
                if any(token in local for token in ("eye","optic","lens")):
                    weight *= 1.2
                amplitude = max(.8,twist*.22)*weight
                side = -1.0 if (seed+len(local)) % 2 else 1.0
                if action in looping:
                    if action in ("walk","sprint","crawl","crawl_sprint","heavy_walk"):
                        speed = 1.0 if action in ("walk","heavy_walk") else 1.45 if action in ("sprint","crawl_sprint") else .82
                        amount = amplitude*speed
                        values = ((-amount*math.sin(phase),0,side*amount*.16),
                                  (amount*math.sin(phase+.95),0,-side*amount*.16),
                                  (-amount*math.sin(phase),0,side*amount*.16))
                        positions = ((0,0,0),(0,abs(amount)*.006,0),(0,0,0))
                    elif action == "hover":
                        values = ((amplitude*.42,0,side*amplitude*.2),(-amplitude*.42,0,-side*amplitude*.2),(amplitude*.42,0,side*amplitude*.2))
                        positions = ((0,0,0),(0,.08,0),(0,0,0))
                    else:
                        sway = amplitude*(.18 if action in ("watch_idle","statue_idle") else .42)
                        values = ((sway*math.sin(phase),0,side*sway*.2),
                                  (-sway*math.sin(phase),side*sway*.18,-side*sway*.2),
                                  (sway*math.sin(phase),0,side*sway*.2))
                        positions = ((0,0,0),(0,.035,0),(0,0,0))
                elif action in striking:
                    strike = amplitude*(1.45 if action in ("ground_slam","drop","attack_heavy") else 1.0)
                    values = ((0,0,0),(side*strike*.7,-side*strike*.32,side*strike),(side*strike*.12,0,-side*strike*.18))
                    impact = -.24 if action in ("ground_slam","drop") else -.08
                    positions = ((0,0,0),(0,impact,0),(0,.025,0))
                elif action in descending:
                    direction = -1.0 if action == "burrow" else 1.0
                    values = ((0,0,0),(direction*amplitude*.45,side*amplitude*.18,0),(direction*amplitude*.8,side*amplitude*.28,0))
                    positions = ((0,0,0),(0,-direction*.14,0),(0,-direction*.28,0))
                elif action.startswith("death"):
                    values = ((0,0,0),(amplitude*.6,side*amplitude*.25,0),(amplitude*1.35,side*amplitude*.55,side*amplitude*.18))
                    positions = ((0,0,0),(0,-.1,0),(0,-.28,0))
                else:
                    values = ((0,0,0),(side*amplitude*.5,0,amplitude*.25),(0,0,0))
                    positions = ((0,0,0),(0,.03,0),(0,0,0))
                keys = {"0.0":[round(v,3) for v in values[0]],str(middle):[round(v,3) for v in values[1]],str(duration):[round(v,3) for v in values[2]]}
                position_keys = {"0.0":[round(v,3) for v in positions[0]],str(middle):[round(v,3) for v in positions[1]],str(duration):[round(v,3) for v in positions[2]]}
                tracks[bone_name] = {"rotation":keys,"position":position_keys}


def main():
    additions_by_entity={}
    rig_bones_by_entity={}
    for e in IDS:
        src=SRC/"geo/entity"/(e+".geo.json")
        data=json.loads(src.read_text(encoding="utf-8"))
        rig=data["minecraft:geometry"][0]
        additions=anatomy(e)+sculpt(e,rig)
        scale=FAMILY_SCALE[FAMILY[e]]
        texture_width=rig["description"]["texture_width"]
        texture_height=rig["description"]["texture_height"]
        for feature in additions:
            pivot=feature.get("pivot",[0,0,0])
            for geometry in feature.get("cubes",[]):
                origin=geometry["origin"]
                size=geometry["size"]
                for axis in (0,2):
                    origin[axis]=round(pivot[axis]+(origin[axis]-pivot[axis])*scale,4)
                    size[axis]=round(size[axis]*scale,4)
                uv=geometry.get("uv")
                if isinstance(uv,list) and len(uv)>=2:
                    uv_width=2.0*(size[0]+size[2])
                    uv_height=size[1]+2.0*size[2]
                    fit_scale=min(1.0,texture_width/max(uv_width,1e-6),texture_height/max(uv_height,1e-6))
                    if fit_scale<1.0:
                        for axis in range(3):
                            origin[axis]=round(pivot[axis]+(origin[axis]-pivot[axis])*fit_scale,4)
                            size[axis]=round(size[axis]*fit_scale,4)
                        uv_width=2.0*(size[0]+size[2])
                        uv_height=size[1]+2.0*size[2]
                    uv[0]=round(max(0.0,min(float(uv[0]),texture_width-uv_width)),4)
                    uv[1]=round(max(0.0,min(float(uv[1]),texture_height-uv_height)),4)
        names={b["name"] for b in rig["bones"]}
        rig_bones=set(names)
        for bone in additions:
            if bone["name"] not in names:
                rig["bones"].append(bone)
                names.add(bone["name"])
        reflect_rig(rig)
        dest=OUT/"geo/entity"/src.name; dest.parent.mkdir(parents=True,exist_ok=True)
        dest.write_text(json.dumps(data,indent=2)+"\n",encoding="utf-8")
        additions_by_entity[e]=additions
        rig_bones_by_entity[e]=rig_bones
    src=SRC/"animations/entity/outlands_monster.animation.json"
    anim=json.loads(src.read_text(encoding="utf-8"))["animations"]
    for e in IDS:
        idle_name="animation.outlands.idle_"+e
        alert_name="animation.outlands.alert_"+e
        if idle_name not in anim:
            raise SystemExit("Missing idle animation template "+idle_name)
        if alert_name not in anim:
            anim[alert_name]=copy.deepcopy(anim[idle_name])
        anim[alert_name]["loop"]=True
    for e in IDS:
        for action in ("idle","walk","sprint","attack","death","alert"):
            name="animation.outlands."+action+"_"+e
            if name not in anim: raise SystemExit("Missing required animation "+name)
            clip=anim[name]; duration=float(clip.get("animation_length",1))
            mid=round(duration*(.34 if action in ("attack","death") else .5),3)
            for b in additions_by_entity[e]:
                n=b["name"].lower()
                if e in ("almighty","colossus","fear","null","null_apostle","nightmare_unbound","nightmare_wardened","nightmare_watcher"):
                    if action=="idle": amp=5 if any(x in n for x in ("crown","eye","optic","tendril","mantle","shroud")) else 2.4
                    elif action=="walk": amp=12 if any(x in n for x in ("finger","tendril","mantle","shroud","crown")) else 6
                    elif action=="sprint": amp=20 if any(x in n for x in ("finger","tendril","mantle","shroud","crown")) else 10
                    elif action=="attack": amp=48 if any(x in n for x in ("jaw","fang","finger","tendril","gauntlet","forearm","battering")) else 32
                    else: amp=36 if any(x in n for x in ("tendril","crown","shroud","mantle","robe")) else 20
                elif e in ("stalker","hunter","lurker","observer","stillborn_statue","nightmare_false_survivor","pilgrim","agitated_one"):
                    if action=="idle": amp=8 if ("eye" in n or "lens" in n) else 2.2 if ("tendon" in n or "tendril" in n or "cable" in n or "cord" in n) else 1.8 if ("mantle" in n or "hood" in n) else .7
                    elif action=="walk": amp=8 if ("claw" in n or "feeler" in n or "finger" in n or "hook" in n or "spur" in n) else 5 if ("mantle" in n or "hood" in n or "cord" in n) else 2
                    elif action=="sprint": amp=14 if ("claw" in n or "finger" in n or "hook" in n or "spur" in n) else 8 if ("mantle" in n or "hood" in n or "cord" in n) else 5
                    elif action=="attack": amp=38 if ("jaw" in n or "fang" in n or "mandible" in n or "hook" in n or "claw" in n) else 24
                    else: amp=24 if ("tendon" in n or "tendril" in n or "cable" in n or "cord" in n) else 12
                elif e in ("burrower","dredge","howler","nightmare_hound","cave_jar","ceiling_dweller","mimic","death"):
                    if action=="idle": amp=3.8 if any(x in n for x in ("tendril","gill","sac","robe","tail","feeler")) else 1.2
                    elif action=="walk": amp=10 if any(x in n for x in ("claw","hook","tarsus","blade","dewclaw","sickle")) else 6 if any(x in n for x in ("tail","gill","tendril","robe")) else 3
                    elif action=="sprint": amp=18 if any(x in n for x in ("claw","hook","tarsus","blade","dewclaw","sickle")) else 11 if any(x in n for x in ("tail","gill","tendril","robe")) else 6
                    elif action=="attack": amp=42 if any(x in n for x in ("jaw","fang","tooth","mandible","sickle","hook","blade")) else 28
                    else: amp=28 if any(x in n for x in ("jaw","fang","tooth","mandible","tendril","gill","tail","robe")) else 14
                elif action=="idle": amp=1.4 if ("tendon" in n or "tendril" in n) else .7
                elif action=="walk": amp=5 if ("claw" in n or "feeler" in n) else 2
                elif action=="sprint": amp=11 if ("claw" in n or "mandible" in n) else 5
                elif action=="attack": amp=34 if ("jaw" in n or "fang" in n or "mandible" in n) else 24
                else: amp=20 if ("tendon" in n or "tendril" in n) else 12
                if action in ("idle","walk","sprint"):
                    vals=([ -amp,0,-amp*.25],[amp,0,amp*.25],[-amp,0,-amp*.25])
                elif action=="attack": vals=([0,0,0],[-amp,0,amp*.25],[amp*.3,0,-amp*.1])
                else: vals=([0,0,0],[amp,0,amp*.2],[amp*1.6,0,amp*.35])
                if ("eye" in n or "lens" in n) and e in ("observer","ceiling_dweller","burrower","dredge","nightmare_hound","cave_jar","howler","mimic","death"):
                    if action=="idle": vals=([0,-14,0],[0,16,0],[0,-14,0])
                    elif action in ("walk","sprint"): vals=([0,-8,0],[0,10,0],[0,-8,0])
                    elif action=="attack": vals=([0,0,0],[0,22,0],[0,-12,0])
                if e=="colossus" and action in ("walk","sprint","attack"):
                    vals=([0,0,0],[amp*.8,0,amp*.2],[-amp*.45,0,-amp*.1])
                elif e=="almighty" and action=="idle":
                    vals=([-amp*.7,0,-amp*.5],[amp*.7,0,amp*.5],[-amp*.7,0,-amp*.5])
                elif e=="fear" and action in ("idle","walk","sprint"):
                    vals=([amp*.8,0,-amp*.7],[-amp*.8,0,amp*.7],[amp*.8,0,-amp*.7])
                elif e in ("null","nightmare_unbound") and action in ("idle","walk","sprint"):
                    vals=([-amp,amp*.35,amp*.6],[amp,-amp*.35,-amp*.6],[-amp,amp*.35,amp*.6])
                elif e=="nightmare_watcher" and action=="idle" and ("eye" in n or "optic" in n):
                    vals=([0,-24,0],[0,24,0],[0,-24,0])
                elif e=="nightmare_wardened" and action=="attack":
                    vals=([0,0,0],[-amp*.5,0,amp*.8],[amp*.9,0,-amp*.3])
                clip.setdefault("bones",{})[b["name"]]={"rotation":{"0.0":vals[0],str(mid):vals[1],str(duration):vals[2]}}
            enhance_motion(e, action, clip, additions_by_entity[e], rig_bones_by_entity[e])
    enhance_shared_motion(anim, additions_by_entity)
    reflect_animations(anim)
    dest=OUT/"animations/entity/outlands_monster.animation.json"
    dest.parent.mkdir(parents=True,exist_ok=True)
    dest.write_text(json.dumps({"format_version":"1.8.0","animations":anim},indent=2)+"\n",encoding="utf-8")
    print("Generated unique anatomy for 24 creatures and articulated all 144 creature-specific clips.")

if __name__=="__main__": main()
