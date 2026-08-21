package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.AttackEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.WorldUtils;
import net.minecraft.util.hit.HitResult;

public final class NoHitDelay extends Module {
    private final BooleanSetting onlyWeapon = new BooleanSetting(EncryptedString.of("Only weapon"), true);
    private final BooleanSetting antiMiss = new BooleanSetting(EncryptedString.of("Anti Miss Delay"), true)
            .setDescription(EncryptedString.of("Prevents the 10-tick attack cooldown penalty on missing"));

    public NoHitDelay() {
        super(EncryptedString.of("No Hit Delay"),
                EncryptedString.of("Removes hit/miss delays for faster attacking"),
                -1,
                Category.COMBAT);
        addSettings(onlyWeapon, antiMiss);
    }

    @Subscribe
    public void onAttack(AttackEvent event) {
        if (onlyWeapon.getValue() && !WorldUtils.isWeapon(mc.player.getMainHandStack()))
            return;

        if (antiMiss.getValue() && mc.crosshairTarget != null) {
            // If the player hits Air or a Block, Minecraft applies a 10-tick attack cooldown penalty.
            // By cancelling the AttackEvent early, Minecraft aborts the doAttack method completely,
            // bypassing the penalty while still allowing our AutoClicker/TriggerBot to run perfectly.
            if (mc.crosshairTarget.getType() == HitResult.Type.MISS || mc.crosshairTarget.getType() == HitResult.Type.BLOCK) {
                event.cancel();
            }
        }
    }
}
