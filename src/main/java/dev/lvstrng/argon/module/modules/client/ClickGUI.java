package dev.lvstrng.argon.module.modules.client;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.HudRenderEvent;
import dev.lvstrng.argon.event.events.PacketReceiveEvent;
import dev.lvstrng.argon.gui.ClickGui;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import org.lwjgl.glfw.GLFW;

public final class ClickGUI extends Module {
	public static final NumberSetting red = new NumberSetting(EncryptedString.of("Red"), 0, 255, 255, 1);
	public static final NumberSetting green = new NumberSetting(EncryptedString.of("Green"), 0, 255, 0, 1);
	public static final NumberSetting blue = new NumberSetting(EncryptedString.of("Blue"), 0, 255, 50, 1);

	public static final NumberSetting alphaWindow = new NumberSetting(EncryptedString.of("Window Alpha"), 0, 255, 170, 1);

	public static final BooleanSetting breathing = new BooleanSetting(EncryptedString.of("Breathing"), true)
			.setDescription(EncryptedString.of("Color breathing effect (only with rainbow off)"));
	public static final BooleanSetting rainbow = new BooleanSetting(EncryptedString.of("Rainbow"), true)
			.setDescription(EncryptedString.of("Enables LGBTQ mode"));

	public static final BooleanSetting background = new BooleanSetting(EncryptedString.of("Background"), false).setDescription(EncryptedString.of("Renders the background of the Click Gui"));
	public static final BooleanSetting customFont = new BooleanSetting(EncryptedString.of("Custom Font"), true);

	private final BooleanSetting preventClose = new BooleanSetting(EncryptedString.of("Prevent Close"), true)
			.setDescription(EncryptedString.of("For servers with freeze plugins that don't let you open the GUI"));

	public static final NumberSetting roundQuads = new NumberSetting(EncryptedString.of("Roundness"), 1, 10, 5, 1);
	public static final ModeSetting<AnimationMode> animationMode = new ModeSetting<>(EncryptedString.of("Animations"), AnimationMode.Normal, AnimationMode.class);
	public static final BooleanSetting antiAliasing = new BooleanSetting(EncryptedString.of("MSAA"), true)
			.setDescription(EncryptedString.of("Anti Aliasing | This can impact performance if you're using tracers but gives them a smoother look |"));

	public enum AnimationMode {
		Normal, Positive, Off;
	}

	public ClickGUI() {
		super(EncryptedString.of("Titans Client"),
				EncryptedString.of("Settings for the client"),
				GLFW.GLFW_KEY_RIGHT_SHIFT,
				Category.CLIENT);

		addSettings(red, green, blue, alphaWindow, breathing, rainbow, background, preventClose, roundQuads, animationMode, antiAliasing);
	}

	@Override
	public void onEnable() {
		System.out.println("[TitansClient] ClickGUI onEnable called! clickGui object: " + TitansClient.INSTANCE.clickGui);
		TitansClient.INSTANCE.previousScreen = mc.currentScreen;

		if (TitansClient.INSTANCE.clickGui != null) {
			mc.setScreenAndRender(TitansClient.INSTANCE.clickGui);
		} else if (mc.currentScreen instanceof InventoryScreen) {
			TitansClient.INSTANCE.guiInitialized = true;
		}
	}

	@Override
	public void onDisable() {
		if (mc.currentScreen instanceof ClickGui) {
			TitansClient.INSTANCE.clickGui.close();
			mc.setScreenAndRender(TitansClient.INSTANCE.previousScreen);
			TitansClient.INSTANCE.clickGui.onGuiClose();
		} else if (mc.currentScreen instanceof InventoryScreen) {
			TitansClient.INSTANCE.guiInitialized = false;
		}
	}

	@Subscribe
	public void onPacketReceive(PacketReceiveEvent event) {
		if (TitansClient.INSTANCE.guiInitialized) {
			if (event.packet instanceof OpenScreenS2CPacket) {
				if (preventClose.getValue())
					event.cancel();
			}
		}
	}

	@Subscribe
	public void onHudRender(HudRenderEvent event) {
		// Render ClickGUI in POST phase, on top of everything else
		if (event.getPhase() == HudRenderEvent.Phase.POST) {
			if (mc.currentScreen == TitansClient.INSTANCE.clickGui) {
				int mouseX = (int) (mc.mouse.getX() * (double) mc.getWindow().getScaledWidth() / (double) mc.getWindow().getWidth());
				int mouseY = (int) (mc.mouse.getY() * (double) mc.getWindow().getScaledHeight() / (double) mc.getWindow().getHeight());
				TitansClient.INSTANCE.clickGui.render(event.context, mouseX, mouseY, event.tickDelta);
			}
		}
	}
}

