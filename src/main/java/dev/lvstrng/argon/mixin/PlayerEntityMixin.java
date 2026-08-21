package dev.lvstrng.argon.mixin;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.module.modules.combat.KeepSprint;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

    @Redirect(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;setVelocity(Lnet/minecraft/util/math/Vec3d;)V"))
    private void onAttackSetVelocity(PlayerEntity instance, Vec3d velocity) {
        if (TitansClient.INSTANCE != null && TitansClient.INSTANCE.getModuleManager() != null) {
            KeepSprint keepSprint = TitansClient.INSTANCE.getModuleManager().getModule(KeepSprint.class);
            if (keepSprint != null && keepSprint.isEnabled()) {
                Vec3d newVel = keepSprint.getModifiedVelocity(instance);
                instance.setVelocity(newVel);
                return;
            }
        }
        instance.setVelocity(velocity);
    }

    @Redirect(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;setSprinting(Z)V"))
    private void onAttackSetSprinting(PlayerEntity instance, boolean sprinting) {
        if (TitansClient.INSTANCE != null && TitansClient.INSTANCE.getModuleManager() != null) {
            KeepSprint keepSprint = TitansClient.INSTANCE.getModuleManager().getModule(KeepSprint.class);
            if (keepSprint != null && keepSprint.isEnabled() && keepSprint.shouldKeepSprinting(instance)) {
                return;
            }
        }
        instance.setSprinting(sprinting);
    }
}
