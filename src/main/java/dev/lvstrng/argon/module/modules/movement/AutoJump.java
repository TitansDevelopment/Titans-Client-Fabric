package dev.lvstrng.argon.module.modules.movement;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SlimeBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public final class AutoJump extends Module {

    private final BooleanSetting inInv = new BooleanSetting(EncryptedString.of("InInv"), false);
    
    // SlimeBlocks
    private final BooleanSetting slimeBlocks = new BooleanSetting(EncryptedString.of("SlimeBlocks"), true);
    private final BooleanSetting slimeOnlyMove = new BooleanSetting(EncryptedString.of("Slime OnlyWhileMove"), false);
    private final BooleanSetting slimeOnlySprint = new BooleanSetting(EncryptedString.of("Slime OnlyAtSprint"), false);
    
    // Stairs
    private final BooleanSetting stairs = new BooleanSetting(EncryptedString.of("Stairs"), true);
    private final BooleanSetting stairsOnlyMove = new BooleanSetting(EncryptedString.of("Stairs OnlyWhileMove"), true);
    private final BooleanSetting stairsOnlySprint = new BooleanSetting(EncryptedString.of("Stairs OnlyAtSprint"), true);
    
    // HalfSlabs
    private final BooleanSetting halfSlabs = new BooleanSetting(EncryptedString.of("HalfSlabs"), true);
    private final BooleanSetting slabOnlyMove = new BooleanSetting(EncryptedString.of("Slab OnlyWhileMove"), false);
    private final BooleanSetting slabOnlySprint = new BooleanSetting(EncryptedString.of("Slab OnlyAtSprint"), false);

    public AutoJump() {
        super(EncryptedString.of("AutoJump"),
                EncryptedString.of("Automatically jumps on specific blocks to keep momentum"),
                -1,
                Category.MOVEMENT);
        addSettings(inInv, slimeBlocks, slimeOnlyMove, slimeOnlySprint, stairs, stairsOnlyMove, stairsOnlySprint, halfSlabs, slabOnlyMove, slabOnlySprint);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.world == null) return;

        if (!inInv.getValue() && mc.currentScreen instanceof HandledScreen) return;
        if (!mc.player.isOnGround()) return;

        BlockPos pos = BlockPos.ofFloored(mc.player.getX(), mc.player.getY() - 0.1, mc.player.getZ());
        Block block = mc.world.getBlockState(pos).getBlock();

        boolean shouldJump = false;

        boolean isMoving = mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0;
        boolean isSprinting = mc.player.isSprinting();

        if (slimeBlocks.getValue() && block instanceof SlimeBlock) {
            if ((!slimeOnlyMove.getValue() || isMoving) && (!slimeOnlySprint.getValue() || isSprinting)) {
                shouldJump = true;
            }
        } else if (stairs.getValue() && block instanceof StairsBlock) {
            if ((!stairsOnlyMove.getValue() || isMoving) && (!stairsOnlySprint.getValue() || isSprinting)) {
                shouldJump = true;
            }
        } else if (halfSlabs.getValue() && block instanceof SlabBlock) {
            if ((!slabOnlyMove.getValue() || isMoving) && (!slabOnlySprint.getValue() || isSprinting)) {
                shouldJump = true;
            }
        }

        if (shouldJump) {
            mc.player.jump();
        }
    }
}
