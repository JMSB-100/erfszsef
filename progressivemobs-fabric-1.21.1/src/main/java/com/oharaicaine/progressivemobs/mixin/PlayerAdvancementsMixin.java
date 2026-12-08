package com.oharaicaine.progressivemobs.mixin;

import com.oharaicaine.progressivemobs.AchievementHandler;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsMixin {
    @Shadow private ServerPlayer player;

    @Shadow public abstract AdvancementProgress getOrStartProgress(AdvancementHolder holder);

    /** award() returns true when a criterion was newly granted; if that completed the advancement, notify. */
    @Inject(method = "award", at = @At("RETURN"))
    private void progressivemobs$onAward(AdvancementHolder holder, String criterion, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && getOrStartProgress(holder).isDone()) {
            AchievementHandler.onAdvancementEarned(player, holder);
        }
    }
}
