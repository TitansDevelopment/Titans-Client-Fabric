package dev.lvstrng.argon.mixin;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.module.modules.combat.Hitbox;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    private void onGetTargetingMargin(CallbackInfoReturnable<Float> cir) {
        if (TitansClient.INSTANCE != null && TitansClient.INSTANCE.getModuleManager() != null) {
            Hitbox hitbox = TitansClient.INSTANCE.getModuleManager().getModule(Hitbox.class);
            if (hitbox != null && hitbox.isEnabled()) {
                float margin = hitbox.getExtraMargin((Entity) (Object) this);
                if (margin > 0.0f) {
                    cir.setReturnValue(cir.getReturnValueF() + margin);
                }
            }
        }
    }
}
