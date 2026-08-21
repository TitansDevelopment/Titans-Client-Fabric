package dev.lvstrng.argon.module.modules.player;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public final class GuiMove extends Module {

    private final BooleanSetting inventory = new BooleanSetting(EncryptedString.of("Inventory"), true);
    private final BooleanSetting container = new BooleanSetting(EncryptedString.of("Container"), true);
    private final BooleanSetting deathScreen = new BooleanSetting(EncryptedString.of("DeathScreen"), true);
    private final BooleanSetting otherScreens = new BooleanSetting(EncryptedString.of("OtherScreens"), true);

    private final BooleanSetting sneak = new BooleanSetting(EncryptedString.of("Sneak"), false);
    private final BooleanSetting jump = new BooleanSetting(EncryptedString.of("Jump"), true);
    private final BooleanSetting moveOnlyOnGround = new BooleanSetting(EncryptedString.of("MoveOnlyOnGround"), false);
    private final BooleanSetting sneakMotion = new BooleanSetting(EncryptedString.of("SneakMotionWhileMovement"), false);

    private final NumberSetting multiplierForward = new NumberSetting(EncryptedString.of("MotionMultiplierForward"), 0.0, 2.0, 1.0, 0.1);
    private final NumberSetting multiplierDiagonal = new NumberSetting(EncryptedString.of("MotionMultiplierDiagonal"), 0.0, 2.0, 1.0, 0.1);

    public GuiMove() {
        super(EncryptedString.of("GuiMove"),
                EncryptedString.of("Allows you to move while GUIs are open"),
                -1,
                Category.PLAYER);
        addSettings(inventory, container, deathScreen, otherScreens, sneak, jump, moveOnlyOnGround, sneakMotion, multiplierForward, multiplierDiagonal);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.currentScreen == null) return;

        boolean allow = false;
        if (mc.currentScreen instanceof InventoryScreen) {
            allow = inventory.getValue();
        } else if (mc.currentScreen instanceof GenericContainerScreen) {
            allow = container.getValue();
        } else if (mc.currentScreen instanceof DeathScreen) {
            allow = deathScreen.getValue();
        } else {
            allow = otherScreens.getValue();
        }

        if (!allow) return;
        if (moveOnlyOnGround.getValue() && !mc.player.isOnGround()) return;

        boolean forward = mc.options.forwardKey.isPressed();
        boolean back = mc.options.backKey.isPressed();
        boolean left = mc.options.leftKey.isPressed();
        boolean right = mc.options.rightKey.isPressed();
        boolean doJump = jump.getValue() && mc.options.jumpKey.isPressed();
        boolean doSneak = sneak.getValue() && mc.options.sneakKey.isPressed();

        float forwardSpeed = 0;
        float sidewaysSpeed = 0;

        if (forward) forwardSpeed += 1;
        if (back) forwardSpeed -= 1;
        if (left) sidewaysSpeed += 1;
        if (right) sidewaysSpeed -= 1;

        if (doSneak || sneakMotion.getValue()) {
            forwardSpeed *= 0.3f;
            sidewaysSpeed *= 0.3f;
        }

        if (forwardSpeed != 0 || sidewaysSpeed != 0) {
            float multiplier = (forwardSpeed != 0 && sidewaysSpeed != 0) ? multiplierDiagonal.getValueFloat() : multiplierForward.getValueFloat();
            
            float yaw = mc.player.getYaw();
            if (forwardSpeed < 0) yaw += 180;
            float f = forwardSpeed < 0 ? -0.5f : (forwardSpeed > 0 ? 0.5f : 1.0f);
            
            if (sidewaysSpeed > 0) yaw -= 90 * f;
            if (sidewaysSpeed < 0) yaw += 90 * f;

            double yawRad = Math.toRadians(yaw);
            double speed = 0.2873 * multiplier; // base speed

            mc.player.setVelocity(
                -Math.sin(yawRad) * speed,
                mc.player.getVelocity().y,
                Math.cos(yawRad) * speed
            );
        }

        if (doJump && mc.player.isOnGround()) {
            mc.player.jump();
        }
    }
}
