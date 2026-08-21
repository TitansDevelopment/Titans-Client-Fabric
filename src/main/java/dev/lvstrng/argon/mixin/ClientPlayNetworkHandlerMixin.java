package dev.lvstrng.argon.mixin;

import dev.lvstrng.argon.TitansClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Inject(method = "sendChatMessage(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void onSendChatMessage(String content, CallbackInfo ci) {
        if (TitansClient.INSTANCE != null && TitansClient.INSTANCE.getCommandManager() != null) {
            if (content.startsWith(TitansClient.INSTANCE.getCommandManager().getPrefix())) {
                TitansClient.INSTANCE.getCommandManager().processCommand(content);
                ci.cancel();
            }
        }
    }
}
