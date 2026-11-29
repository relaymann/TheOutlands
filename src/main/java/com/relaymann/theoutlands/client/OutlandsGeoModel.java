package com.relaymann.theoutlands.client;

import com.relaymann.theoutlands.TheOutlands;
import com.relaymann.theoutlands.entity.OutlandsGeoMonster;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public final class OutlandsGeoModel<T extends OutlandsGeoMonster> extends GeoModel<T> {
    private ResourceLocation modelFor(T entity) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
        return ResourceLocation.fromNamespaceAndPath(TheOutlands.MOD_ID, "geo/entity/" + id + ".geo.json");
    }
    private static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath(TheOutlands.MOD_ID, "animations/entity/outlands_monster.animation.json");

    @Override public ResourceLocation getModelResource(T entity) { return modelFor(entity); }

    @Override public ResourceLocation getTextureResource(T entity) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
        if (id.startsWith("nightmare_")) {
            return ResourceLocation.fromNamespaceAndPath(TheOutlands.MOD_ID, "textures/entity/nightmare/" + id.substring("nightmare_".length()) + ".png");
        }
        return ResourceLocation.fromNamespaceAndPath(TheOutlands.MOD_ID, "textures/entity/" + id + ".png");
    }

    @Override public ResourceLocation getAnimationResource(T entity) { return ANIMATIONS; }

    @Override
    public void setCustomAnimations(T entity, long instanceId, AnimationState<T> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);
        GeoBone head = getAnimationProcessor().getBone("head");
        if (head == null) return;

        EntityModelData look = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        if (look != null) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
            float yawLimit = (id.equals("observer") || id.equals("nightmare_watcher")) ? 42.0F : 28.0F;
            float pitchLimit = (id.equals("observer") || id.equals("nightmare_watcher")) ? 24.0F : 17.0F;
            float yaw = Mth.clamp(look.netHeadYaw(), -yawLimit, yawLimit);
            float pitch = Mth.clamp(look.headPitch(), -pitchLimit, pitchLimit);
            head.setRotY(head.getRotY() + yaw * Mth.DEG_TO_RAD * 0.72F);
            head.setRotX(head.getRotX() + pitch * Mth.DEG_TO_RAD * 0.72F);

            GeoBone leftEye = getAnimationProcessor().getBone("eye_left");
            GeoBone rightEye = getAnimationProcessor().getBone("eye_right");
            GeoBone leftPupil = getAnimationProcessor().getBone("pupil_left");
            GeoBone rightPupil = getAnimationProcessor().getBone("pupil_right");
            float eyeYaw = Mth.clamp(yaw * Mth.DEG_TO_RAD * 0.22F, -0.16F, 0.16F);
            float eyePitch = Mth.clamp(pitch * Mth.DEG_TO_RAD * 0.18F, -0.11F, 0.11F);
            float pupilYaw = Mth.clamp(yaw * Mth.DEG_TO_RAD * 0.42F, -0.24F, 0.24F);
            float pupilPitch = Mth.clamp(pitch * Mth.DEG_TO_RAD * 0.36F, -0.18F, 0.18F);
            if (leftEye != null) { leftEye.setRotY(leftEye.getRotY() + eyeYaw); leftEye.setRotX(leftEye.getRotX() + eyePitch); }
            if (rightEye != null) { rightEye.setRotY(rightEye.getRotY() + eyeYaw * 0.94F); rightEye.setRotX(rightEye.getRotX() + eyePitch * 0.92F); }
            if (leftPupil != null) { leftPupil.setRotY(leftPupil.getRotY() + pupilYaw); leftPupil.setRotX(leftPupil.getRotX() + pupilPitch); }
            if (rightPupil != null) { rightPupil.setRotY(rightPupil.getRotY() + pupilYaw * 0.96F); rightPupil.setRotX(rightPupil.getRotX() + pupilPitch * 0.94F); }
        }

        String creatureId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
        animateSecondaryAnatomy(entity, animationState, creatureId);

        GeoBone jaw = getAnimationProcessor().getBone("jaw");
        if (jaw != null && (entity.getType() == com.relaymann.theoutlands.entity.OutlandsEntities.STALKER.get()
                || entity.getType() == com.relaymann.theoutlands.entity.OutlandsEntities.DEATH.get()
                || entity.getType() == com.relaymann.theoutlands.entity.OutlandsEntities.NIGHTMARE_FALSE_SURVIVOR.get())) {
            float twitch = Mth.sin((entity.tickCount + animationState.getPartialTick()) * 0.19F) * 0.018F;
            jaw.setRotX(jaw.getRotX() + twitch);
        }
    }

    private void animateSecondaryAnatomy(T entity, AnimationState<T> animationState, String id) {
        float time = entity.tickCount + animationState.getPartialTick();
        boolean moving = entity.getDeltaMovement().horizontalDistanceSqr() > 0.0004D;
        float phase = time * (moving ? 0.28F : 0.105F) + (id.hashCode() & 255) * 0.013F;
        float breath = Mth.sin(phase) * (moving ? 0.012F : 0.026F);
        float sway = Mth.sin(phase * 0.73F + 1.1F) * (moving ? 0.035F : 0.018F);
        addBoneRotation("body", breath * 0.22F, 0.0F, sway * 0.18F);
        addBoneRotation("head", -breath * 0.3F, sway * 0.3F, 0.0F);
        addBoneRotation("jaw", Mth.sin(phase * 1.7F) * 0.004F, 0.0F, 0.0F);
        addBoneRotation("spine", breath, 0.0F, sway);
        addBoneRotation("neck", -breath * 0.7F, sway * 0.35F, 0.0F);
        addBoneRotation("shoulder_left", sway * 0.6F, 0.0F, breath);
        addBoneRotation("shoulder_right", -sway * 0.6F, 0.0F, -breath);
        addBoneRotation("left_tendril", 0.0F, sway, Mth.sin(phase * 0.91F) * 0.065F);
        addBoneRotation("right_tendril", 0.0F, -sway, -Mth.sin(phase * 0.87F + 0.8F) * 0.065F);
        addBoneRotation("tendril_left", 0.0F, sway, Mth.sin(phase * 0.91F) * 0.065F);
        addBoneRotation("tendril_right", 0.0F, -sway, -Mth.sin(phase * 0.87F + 0.8F) * 0.065F);
        addBoneRotation("tail", 0.0F, Mth.sin(phase * 0.68F) * 0.055F, 0.0F);
        addBoneRotation("tail_tip", 0.0F, Mth.sin(phase * 0.94F + 0.6F) * 0.09F, 0.0F);
        addBoneRotation("wing_left", 0.0F, 0.0F, Mth.sin(phase * 0.7F) * 0.035F);
        addBoneRotation("wing_right", 0.0F, 0.0F, -Mth.sin(phase * 0.7F) * 0.035F);
        addBoneRotation("finger_left", 0.0F, 0.0F, Mth.sin(phase * 1.3F) * 0.045F);
        addBoneRotation("finger_right", 0.0F, 0.0F, -Mth.sin(phase * 1.21F) * 0.045F);
    }

    private void addBoneRotation(String name, float x, float y, float z) {
        GeoBone bone = getAnimationProcessor().getBone(name);
        if (bone != null) {
            bone.setRotX(bone.getRotX() + x);
            bone.setRotY(bone.getRotY() + y);
            bone.setRotZ(bone.getRotZ() + z);
        }
    }
}
