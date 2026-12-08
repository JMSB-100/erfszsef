package com.oharaicaine.progressivemobs;

import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.monster.Monster;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProgressiveMobs implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger(Reference.MOD_NAME);

    /** Persisted per-entity difficulty scale (0 = not yet scaled). */
    public static final AttachmentType<Float> SCALE = AttachmentRegistry.createPersistent(
            ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "scale"), Codec.FLOAT);

    public static float getScale(Entity entity) {
        return entity.getAttachedOrElse(SCALE, 0f);
    }

    @Override
    public void onInitialize() {
        ConfigLoader.load();

        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof Monster mob) ProgressEventHandler.onMobJoin(mob, world);
        });

        // Bonus XP: round(scale) extra points when a player kills a scaled monster.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof Monster && source.getEntity() instanceof ServerPlayer
                    && entity.level() instanceof ServerLevel level) {
                int bonus = Math.round(getScale(entity));
                if (bonus > 0) ExperienceOrb.award(level, entity.position(), bonus);
            }
        });
    }
}
