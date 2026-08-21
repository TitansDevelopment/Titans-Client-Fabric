package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class Hotbar extends Module {

    private final NumberSetting hotbarScale = new NumberSetting(EncryptedString.of("HotbarScale"), 1.0, 4.0, 2.0, 0.1);
    private final BooleanSetting armor = new BooleanSetting(EncryptedString.of("Armor"), true);
    private final BooleanSetting armorDurability = new BooleanSetting(EncryptedString.of("ArmorDurability"), true);
    private final BooleanSetting armorShadow = new BooleanSetting(EncryptedString.of("ArmorShadow"), true);
    
    private final BooleanSetting customHotbar = new BooleanSetting(EncryptedString.of("CustomHotbar"), true);
    private final BooleanSetting itemRectangle = new BooleanSetting(EncryptedString.of("ItemRectangle"), true);
    private final BooleanSetting silentSlot = new BooleanSetting(EncryptedString.of("SilentSlot"), false);
    private final BooleanSetting debugInformation = new BooleanSetting(EncryptedString.of("DebugInformation"), true);
    private final BooleanSetting otherPingCalculation = new BooleanSetting(EncryptedString.of("OtherPingCalculation"), true);
    private final BooleanSetting inventoryItems = new BooleanSetting(EncryptedString.of("InventoryItems"), false);

    public Hotbar() {
        super(EncryptedString.of("Hotbar"),
                EncryptedString.of("Customizes the hotbar rendering"),
                -1,
                Category.RENDER);
        addSettings(hotbarScale, armor, armorDurability, armorShadow, customHotbar, itemRectangle, silentSlot, debugInformation, otherPingCalculation, inventoryItems);
    }
}
