package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.mixin.MinecraftClientAccessor;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.MouseSimulation;
import dev.lvstrng.argon.utils.TimerUtils;
import dev.lvstrng.argon.utils.WorldUtils;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public final class AutoClicker extends Module {

    private final BooleanSetting leftClick = new BooleanSetting(EncryptedString.of("Left Click"), true);
    private final MinMaxSetting leftCPS = new MinMaxSetting(EncryptedString.of("Left CPS"), 1, 20, 1, 8, 12);
    private final BooleanSetting onlyWeapons = new BooleanSetting(EncryptedString.of("Only Weapons"), true);

    private final BooleanSetting rightClick = new BooleanSetting(EncryptedString.of("Right Click"), false);
    private final MinMaxSetting rightCPS = new MinMaxSetting(EncryptedString.of("Right CPS"), 1, 30, 1, 12, 16);
    private final BooleanSetting onlyBlocks = new BooleanSetting(EncryptedString.of("Only Blocks"), false);

    private final BooleanSetting holdClick = new BooleanSetting(EncryptedString.of("Require Hold"), true)
            .setDescription(EncryptedString.of("Only clicks if you hold the mouse button"));

    private final TimerUtils leftTimer = new TimerUtils();
    private final TimerUtils rightTimer = new TimerUtils();

    private float currentLeftDelay = 100;
    private float currentRightDelay = 100;

    public AutoClicker() {
        super(EncryptedString.of("Auto Clicker"),
                EncryptedString.of("Automatically clicks for you"),
                -1,
                Category.COMBAT);

        addSettings(leftClick, leftCPS, onlyWeapons, rightClick, rightCPS, onlyBlocks, holdClick);
    }

    @Override
    public void onEnable() {
        randomizeLeftDelay();
        randomizeRightDelay();
        super.onEnable();
    }

    private void randomizeLeftDelay() {
        float cps = leftCPS.getRandomValueFloat();
        currentLeftDelay = cps <= 0 ? 1000 : (1000.0f / cps);
    }

    private void randomizeRightDelay() {
        float cps = rightCPS.getRandomValueFloat();
        currentRightDelay = cps <= 0 ? 1000 : (1000.0f / cps);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.currentScreen != null) return;

        if (leftClick.getValue()) {
            performLeftClick();
        }

        if (rightClick.getValue()) {
            performRightClick();
        }
    }

    private void performLeftClick() {
        if (holdClick.getValue() && GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS) {
            return;
        }

        if (onlyWeapons.getValue() && !WorldUtils.isWeapon(mc.player.getMainHandStack())) {
            return;
        }

        if (mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.BLOCK) {
            return;
        }

        if (mc.player.isUsingItem()) return;

        if (leftTimer.delay(currentLeftDelay)) {
            MouseSimulation.mouseClick(GLFW.GLFW_MOUSE_BUTTON_LEFT);
            ((MinecraftClientAccessor) mc).invokeDoAttack();
            
            randomizeLeftDelay();
            leftTimer.reset();
        }
    }

    private void performRightClick() {
        if (holdClick.getValue() && GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) != GLFW.GLFW_PRESS) {
            return;
        }

        Item mainhand = mc.player.getMainHandStack().getItem();
        Item offhand = mc.player.getOffHandStack().getItem();

        if (mainhand.getComponents().contains(DataComponentTypes.FOOD) || offhand.getComponents().contains(DataComponentTypes.FOOD)) {
            return;
        }
        if (mainhand instanceof RangedWeaponItem || offhand instanceof RangedWeaponItem) {
            return;
        }

        if (onlyBlocks.getValue() && (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.BLOCK)) {
            return;
        }

        if (rightTimer.delay(currentRightDelay)) {
            MouseSimulation.mouseClick(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
            ((MinecraftClientAccessor) mc).invokeDoItemUse();
            
            randomizeRightDelay();
            rightTimer.reset();
        }
    }
}
