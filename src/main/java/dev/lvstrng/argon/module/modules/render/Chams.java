package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.EntityRenderEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.modules.client.ClickGUI;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.ColorUtils;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL11;
import java.awt.Color;

public final class Chams extends Module {
	private final BooleanSetting players = new BooleanSetting(EncryptedString.of("Players"), true);
	private final BooleanSetting throughWalls = new BooleanSetting(EncryptedString.of("Through Walls"), true);
	
	private final BooleanSetting colored = new BooleanSetting(EncryptedString.of("Colored"), true);
	private final NumberSetting alpha = new NumberSetting(EncryptedString.of("Alpha"), 0, 255, 255, 1);

	public Chams() {
		super(EncryptedString.of("Chams"),
				EncryptedString.of("Renders entities through walls"),
				-1,
				Category.RENDER);
		addSettings(players, throughWalls, colored, alpha);
	}

	@Subscribe
	public void onEntityRender(EntityRenderEvent event) {
		if (!shouldRender(event.entity)) return;

		if (event.getPhase() == EntityRenderEvent.Phase.PRE) {
			if (throughWalls.getValue()) {
				// Using Polygon Offset to push the entity rendering depth forward.
				// This is vastly superior to glDisable(GL_DEPTH_TEST) because it preserves internal depth sorting 
				// (e.g. an arm moving behind the body won't render through the body).
				GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
				GL11.glPolygonOffset(1.0f, -1100000.0f);
			}

			if (colored.getValue()) {
				Color c = getColor(alpha.getValueInt());
				// RenderSystem.setShaderColor(c.getRed() / 255f, c.getGreen() / 255f, c.getBlue() / 255f, c.getAlpha() / 255f);
				
				if (c.getAlpha() < 255) {
					// RenderSystem.enableBlend();
					// RenderSystem.defaultBlendFunc();
				}
			}
		} else if (event.getPhase() == EntityRenderEvent.Phase.POST) {
			if (throughWalls.getValue()) {
				GL11.glPolygonOffset(1.0f, 1100000.0f);
				GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
			}

			if (colored.getValue()) {
				// Restore default shader color and blend states
				// RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
				// RenderSystem.disableBlend();
			}
		}
	}

	private boolean shouldRender(Entity entity) {
		if (entity == mc.player) return false;
		if (players.getValue() && entity instanceof PlayerEntity) return true;
		return false;
	}

	private Color getColor(int alphaValue) {
		int red = ClickGUI.red.getValueInt();
		int green = ClickGUI.green.getValueInt();
		int blue = ClickGUI.blue.getValueInt();

		if (ClickGUI.rainbow.getValue())
			return ColorUtils.getBreathingRGBColor(1, alphaValue);
		else
			return new Color(red, green, blue, alphaValue);
	}
}
