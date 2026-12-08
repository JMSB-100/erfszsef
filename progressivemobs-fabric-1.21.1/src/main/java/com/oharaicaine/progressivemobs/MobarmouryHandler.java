package com.oharaicaine.progressivemobs;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.resources.ResourceKey;

import java.util.Random;

public final class MobarmouryHandler {
    private static final Random random = new Random();

    // helmet, chestplate, leggings, boots per tier: leather, chainmail, iron, diamond
    private static final Item[][] ARMOUR = {
            {Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS},
            {Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS},
            {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS},
            {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS}};
    private static final EquipmentSlot[] SLOTS =
            {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static void zombieArmoury(Zombie zombie, float scale) {
        armourSet(zombie, scale);
    }

    public static void skeletonArmoury(AbstractSkeleton skeleton, float scale) {
        armourSet(skeleton, scale);
        if (!(skeleton instanceof WitherSkeleton)) {
            weaponSet(skeleton, scale);
        }
    }

    private static boolean passesRoll(float scale) {
        return 1.0F + random.nextInt(30) + scale * 2.0F >= 30.0F;
    }

    private static int tierRoll(float scale) {
        return 1 + random.nextInt(80) + Math.round(scale * 5.0F);
    }

    private static void weaponSet(AbstractSkeleton mob, float scale) {
        if (!passesRoll(scale)) return;
        int roll = tierRoll(scale);
        ItemStack bow = new ItemStack(Items.BOW);
        if (roll <= 40) {
            enchant(mob, bow, Enchantments.PUNCH, 1);
        } else if (roll <= 70) {
            enchant(mob, bow, Enchantments.POWER, 1);
        } else if (roll <= 90) {
            enchant(mob, bow, Enchantments.FLAME, 1);
        } else {
            enchant(mob, bow, Enchantments.POWER, 2);
            enchant(mob, bow, Enchantments.PUNCH, 1);
            enchant(mob, bow, Enchantments.FLAME, 1);
        }
        mob.setItemSlot(EquipmentSlot.MAINHAND, bow);
    }

    private static void enchant(Mob mob, ItemStack stack, ResourceKey<Enchantment> key, int level) {
        Holder<Enchantment> holder = mob.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
        stack.enchant(holder, level);
    }

    private static void armourSet(Mob mob, float scale) {
        if (!passesRoll(scale)) return;
        int roll = tierRoll(scale);
        int tier = roll <= 40 ? 0 : roll <= 70 ? 1 : roll <= 90 ? 2 : 3;
        for (int i = 0; i < 4; i++) {
            if (random.nextInt(2) == 0) {
                mob.setItemSlot(SLOTS[i], new ItemStack(ARMOUR[tier][i]));
            }
        }
    }

    private MobarmouryHandler() {}
}
