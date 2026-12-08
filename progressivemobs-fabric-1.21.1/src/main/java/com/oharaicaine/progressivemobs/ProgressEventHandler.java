package com.oharaicaine.progressivemobs;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Map;

public final class ProgressEventHandler {

    public static void onMobJoin(Monster mob, ServerLevel level) {
        if (ProgressiveMobs.getScale(mob) != 0) return; // already scaled (reloaded from disk)

        double range = ConfigLoader.checkRange();
        AABB box = mob.getBoundingBox().inflate(range, range * 0.5, range);
        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, box);
        if (players.isEmpty()) return;

        float total = 0;
        for (ServerPlayer p : players) total += playerTier(p);
        applyScaling(mob, total / players.size());
    }

    private static float playerTier(ServerPlayer player) {
        float tier = 0;
        for (Map.Entry<ResourceLocation, Double> e : ConfigLoader.advancements().entrySet()) {
            AdvancementHolder holder = player.server.getAdvancements().get(e.getKey());
            if (holder != null && player.getAdvancements().getOrStartProgress(holder).isDone()) {
                tier += e.getValue().floatValue();
            }
        }
        return tier;
    }

    private static void modify(Monster mob, Holder<Attribute> a, String name, double amount,
                               AttributeModifier.Operation op) {
        AttributeInstance inst = mob.getAttribute(a); // null if this mob lacks the attribute
        if (inst != null) {
            inst.addOrReplacePermanentModifier(new AttributeModifier(
                    ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, name), amount, op));
        }
    }

    private static void applyScaling(Monster mob, float scale) {
        modify(mob, Attributes.ATTACK_DAMAGE, "pmdamage", scale * 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        modify(mob, Attributes.MOVEMENT_SPEED, "pmspeed", scale * 0.03, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        modify(mob, Attributes.MAX_HEALTH, "pmhealth", scale * 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        mob.setHealth(mob.getMaxHealth());
        modify(mob, Attributes.FOLLOW_RANGE, "pmfollow", scale * 3.0, AttributeModifier.Operation.ADD_VALUE);

        if (mob instanceof Zombie zombie) {
            AttributeInstance kb = mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
            if (kb != null) kb.setBaseValue(scale * 0.1);
            MobarmouryHandler.zombieArmoury(zombie, scale);
        }
        if (mob instanceof AbstractSkeleton skeleton) {
            MobarmouryHandler.skeletonArmoury(skeleton, scale);
        }
        mob.setAttached(ProgressiveMobs.SCALE, scale);
    }

    private ProgressEventHandler() {}
}
