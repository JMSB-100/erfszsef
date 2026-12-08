package com.oharaicaine.progressivemobs;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Tells the player when an advancement that counts towards mob difficulty was earned. */
public final class AchievementHandler {
    private static final Component MESSAGE =
            Component.literal("The enemies around you become more powerfull!").withStyle(ChatFormatting.RED);

    public static void onAdvancementEarned(ServerPlayer player, AdvancementHolder holder) {
        if (ConfigLoader.advancements().containsKey(holder.id())) {
            player.sendSystemMessage(MESSAGE);
        }
    }

    private AchievementHandler() {}
}
