package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.EntityRenderEvent;
import dev.lvstrng.argon.event.events.GameRenderEvent;
import dev.lvstrng.argon.event.events.HudRenderEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.ColorUtils;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.ProjectionUtils;
import dev.lvstrng.argon.utils.RenderUtils;
import dev.lvstrng.argon.utils.Utils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import dev.lvstrng.argon.module.modules.client.ClickGUI;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.model.ModelPart;
import org.joml.Vector4f;

import java.awt.*;

public final class PlayerESP extends Module {
	public enum Mode {
		TwoD, ThreeD, Both
	}

	public final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.ThreeD, Mode.class);
	
	private final BooleanSetting targetPlayers = new BooleanSetting(EncryptedString.of("Players"), true);
	private final BooleanSetting targetMobs = new BooleanSetting(EncryptedString.of("Mobs"), false);

	private final BooleanSetting filled3D = new BooleanSetting(EncryptedString.of("Filled (3D)"), true);
	private final BooleanSetting outline = new BooleanSetting(EncryptedString.of("Outline"), true);
	
	private final NumberSetting alpha = new NumberSetting(EncryptedString.of("Alpha"), 0, 255, 100, 1);
	private final NumberSetting width = new NumberSetting(EncryptedString.of("Line width"), 1, 10, 1, 1);
	
	private final BooleanSetting tracers = new BooleanSetting(EncryptedString.of("Tracers"), false);
	private final BooleanSetting healthBar = new BooleanSetting(EncryptedString.of("Health Bar (2D)"), true);
	private final BooleanSetting nameTags = new BooleanSetting(EncryptedString.of("Name Tags"), true);
	private final BooleanSetting throughWalls = new BooleanSetting(EncryptedString.of("Through Walls"), true)
			.setDescription(EncryptedString.of("Renders the ESP even if the entity is behind blocks"));

	public PlayerESP() {
		super(EncryptedString.of("ESP"),
				EncryptedString.of("Advanced rendering of entities"),
				-1,
				Category.RENDER);
		addSettings(mode, targetPlayers, targetMobs, filled3D, outline, alpha, width, tracers, healthBar, nameTags, throughWalls);
	}

	@Subscribe
	public void onEntityRender(EntityRenderEvent event) {
		if (event.getPhase() == EntityRenderEvent.Phase.POST) {
			if (!shouldRender(event.entity)) return;

			LivingEntity living = (LivingEntity) event.entity;
			
			if (mode.isMode(Mode.ThreeD) || mode.isMode(Mode.Both)) {
				Box box = getRenderBox(living, event.tickDelta).expand(0.02);
				MatrixStack matrices = RenderUtils.matrixFrom(0, 0, 0);

				if (filled3D.getValue()) {
					RenderUtils.renderFilledBox(
							matrices, (float) box.minX, (float) box.minY, (float) box.minZ, 
							(float) box.maxX, (float) box.maxY, (float) box.maxZ,
							getEntityColor(living, alpha.getValueInt()).brighter(), throughWalls.getValue()
					);
				}

				if (outline.getValue()) {
					RenderUtils.renderBoxOutline(matrices, box, getEntityColor(living, 255), width.getValueInt(), throughWalls.getValue());
				}
			}

		}
	}

	@Subscribe
	public void onGameRender(GameRenderEvent event) {
		if (event.getPhase() != GameRenderEvent.Phase.POST || mc.world == null || mc.player == null) return;

		if (tracers.getValue() && mc.crosshairTarget != null) {
			Camera camera = mc.gameRenderer.getCamera();
			if (camera == null) return;

			event.matrices.push();
			Vec3d cameraPos = camera.getCameraPos();
			event.matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
			event.matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
			event.matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

			for (Entity entity : mc.world.getEntities()) {
				if (!shouldRender(entity)) continue;
				RenderUtils.renderLine(event.matrices, getEntityColor(entity, 255), mc.crosshairTarget.getPos(), entity.getLerpedPos(RenderUtils.tickProgress()), throughWalls.getValue());
			}
			event.matrices.pop();
		}
	}

	@Subscribe
	public void onHudRender(HudRenderEvent event) {
		if (event.getPhase() != HudRenderEvent.Phase.POST || mc.world == null || mc.player == null) return;

		for (Entity entity : mc.world.getEntities()) {
			if (!shouldRender(entity)) continue;
			
			LivingEntity living = (LivingEntity) entity;
			
			if (mode.isMode(Mode.TwoD) || mode.isMode(Mode.Both)) {
				ScreenBounds bounds = projectBounds(getRenderBox(living, event.tickDelta));
				if (bounds != null && bounds.isValid()) {
					Color color = getEntityColor(living, 255);
					int thickness = Math.max(1, width.getValueInt());

					if (outline.getValue()) {
						Color borderColor = new Color(0, 0, 0, Math.min(255, color.getAlpha()));
						drawOutline(event.context, bounds, thickness + 1, borderColor);
						drawOutline(event.context, bounds, thickness, color);
					}

					if (healthBar.getValue()) {
						float healthPercent = living.getHealth() / living.getMaxHealth();
						int barHeight = (int) ((bounds.maxY - bounds.minY) * healthPercent);
						
						int healthColor = getHealthColor(healthPercent).getRGB();
						int bgColor = new Color(0, 0, 0, 150).getRGB();
						
						int padding = thickness + 2;
						event.context.fill(bounds.minX - padding - 2, bounds.minY, bounds.minX - padding, bounds.maxY, bgColor);
						event.context.fill(bounds.minX - padding - 2, bounds.maxY - barHeight, bounds.minX - padding, bounds.maxY, healthColor);
					}
				}
			}

			if (nameTags.getValue()) {
				drawNameTag(event.context, living, event.tickDelta);
			}
		}
	}

	private void drawNameTag(DrawContext context, LivingEntity living, float tickDelta) {
		String name = living.getName().getString();
		String dist = String.format("%.1fm", living.distanceTo(mc.player));
		String text = name + " | " + dist;
		
		if (healthBar.getValue()) {
			text += String.format(" | %.1f HP", living.getHealth());
		}
		
		int textWidth = mc.textRenderer.getWidth(text);
		
		double x = MathHelper.lerp(tickDelta, living.lastRenderX, living.getX());
		double y = MathHelper.lerp(tickDelta, living.lastRenderY, living.getY()) + living.getHeight() + 0.5;
		double z = MathHelper.lerp(tickDelta, living.lastRenderZ, living.getZ());
		
		ProjectionUtils.ProjectedPoint proj = ProjectionUtils.project(new Vec3d(x, y, z));
		if (proj != null && proj.depth() >= 0 && proj.depth() <= 1) {
			context.getMatrices().pushMatrix();
			context.getMatrices().translate(proj.x(), proj.y());
			
			float scale = Math.max(0.5f, 1.0f - (float)(living.distanceTo(mc.player) / 50.0));
			context.getMatrices().scale(scale, scale);
			
			context.fill(-textWidth / 2 - 2, -mc.textRenderer.fontHeight - 2, textWidth / 2 + 2, 2, new Color(0, 0, 0, 150).getRGB());
			
			Color textColor = getEntityColor(living, 255);
			context.drawText(mc.textRenderer, text, -textWidth / 2, -mc.textRenderer.fontHeight, textColor.getRGB(), false);
			
			context.getMatrices().popMatrix();
		}
	}




	private void drawLineLocal(MatrixStack matrices, Vec3d start, Vec3d end, Color color) {
		RenderUtils.renderLine(matrices, color, start, end, throughWalls.getValue());
	}

	private ScreenBounds projectBounds(Box box) {
		double minX = Double.POSITIVE_INFINITY;
		double minY = Double.POSITIVE_INFINITY;
		double maxX = Double.NEGATIVE_INFINITY;
		double maxY = Double.NEGATIVE_INFINITY;
		int visibleCorners = 0;

		for (double x : new double[]{box.minX, box.maxX}) {
			for (double y : new double[]{box.minY, box.maxY}) {
				for (double z : new double[]{box.minZ, box.maxZ}) {
					ProjectionUtils.ProjectedPoint projected = ProjectionUtils.project(new Vec3d(x, y, z));
					if (projected == null) continue;

					visibleCorners++;
					minX = Math.min(minX, projected.x());
					minY = Math.min(minY, projected.y());
					maxX = Math.max(maxX, projected.x());
					maxY = Math.max(maxY, projected.y());
				}
			}
		}

		if (visibleCorners == 0) return null;
		return new ScreenBounds((int) Math.floor(minX), (int) Math.floor(minY), (int) Math.ceil(maxX), (int) Math.ceil(maxY));
	}

	private void drawOutline(DrawContext context, ScreenBounds bounds, int thickness, Color color) {
		int packedColor = color.getRGB();
		context.fill(bounds.minX, bounds.minY, bounds.maxX, bounds.minY + thickness, packedColor);
		context.fill(bounds.minX, bounds.maxY - thickness, bounds.maxX, bounds.maxY, packedColor);
		context.fill(bounds.minX, bounds.minY + thickness, bounds.minX + thickness, bounds.maxY - thickness, packedColor);
		context.fill(bounds.maxX - thickness, bounds.minY + thickness, bounds.maxX, bounds.maxY - thickness, packedColor);
	}

	private Color getColor(int alpha) {
		int red = ClickGUI.red.getValueInt();
		int green = ClickGUI.green.getValueInt();
		int blue = ClickGUI.blue.getValueInt();

		if (ClickGUI.rainbow.getValue())
			return ColorUtils.getBreathingRGBColor(1, alpha);
		else
			return new Color(red, green, blue, alpha);
	}

	private boolean shouldRender(Entity entity) {
		if (entity == mc.player) return false;
		if (targetPlayers.getValue() && entity instanceof PlayerEntity) return true;
		if (targetMobs.getValue() && entity instanceof MobEntity) return true;
		return false;
	}

	private Box getRenderBox(LivingEntity entity, float tickDelta) {
		double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
		double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
		double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());
		return entity.getBoundingBox().offset(x - entity.getX(), y - entity.getY(), z - entity.getZ());
	}

	private Color getEntityColor(Entity entity, int alphaValue) {
		return getColor(alphaValue);
	}

	private Color getHealthColor(float healthPercent) {
		return new Color(
				Math.min(255, (int) (255 * (1 - healthPercent))),
				Math.min(255, (int) (255 * healthPercent)),
				0
		);
	}

	private record ScreenBounds(int minX, int minY, int maxX, int maxY) {
		private boolean isValid() {
			return maxX > minX && maxY > minY;
		}
	}
}
