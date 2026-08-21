package dev.lvstrng.argon.mixin;

import dev.lvstrng.argon.utils.ClientBranding;
import net.minecraft.client.util.Icons;
import net.minecraft.client.util.Window;
import net.minecraft.resource.ResourcePack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public abstract class WindowMixin {
	@Shadow
	public abstract long getHandle();

	@Inject(method = "setIcon", at = @At("TAIL"))
	private void onSetIcon(ResourcePack resourcePack, Icons icons, CallbackInfo ci) {
		ClientBranding.applyWindowIcon(getHandle());
	}
}
