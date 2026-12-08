package com.oharaicaine.progressivemobs.mixin;

import com.oharaicaine.progressivemobs.ProgressiveMobs;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Scaled mobs deal extra projectile damage (scale * 0.5) to players. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float progressivemobs$extraProjectileDamage(float amount, DamageSource source) {
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            Entity attacker = source.getEntity();
            if (attacker != null) {
                float scale = ProgressiveMobs.getScale(attacker);
                if (scale > 0) return amount + scale * 0.5f;
            }
        }
        return amount;
    }
}
