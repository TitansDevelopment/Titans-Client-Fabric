package dev.lvstrng.argon.mixin;

import dev.lvstrng.argon.module.ModuleManager;
import dev.lvstrng.argon.module.modules.movement.Timer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderTickCounter.Dynamic.class)
public class RenderTickCounterMixin {

    @Shadow public float tickTime;

    @Inject(method = "beginRenderTick", at = @At("HEAD"))
    public void onBeginRenderTick(long timeMillis, boolean ignoreFreeze, CallbackInfoReturnable<Integer> cir) {
        if (ModuleManager.getInstance() != null) {
            Timer timer = ModuleManager.getInstance().getModule(Timer.class);
            if (timer != null && timer.isEnabled()) {
                this.tickTime = 50.0F / Timer.currentMultiplier;
            } else {
                this.tickTime = 50.0F;
            }
        }
    }
}
