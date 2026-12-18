package ru.sonsofpervouralsk.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import ru.sonsofpervouralsk.state.PlayerRole;

import java.util.Random;

/** Шкалы, оверлеи опьянения/жара/отключки, глюки от сигарет, покачивание камеры. */
public class ClientEffects {
	private static final Random RANDOM = new Random();
	private static float swayPhase = 0;
	private static float appliedYawOffset = 0;
	private static float appliedPitchOffset = 0;
	private static int glitchFlash = 0;

	public static void tick(Minecraft client) {
		if (ClientState.glitchTicks > 0) {
			ClientState.glitchTicks--;
			if (ClientState.glitchTicks % 12 == 0) glitchFlash = 6;
		}
		if (glitchFlash > 0) glitchFlash--;
		if (ClientState.gameOverTicks > 0) ClientState.gameOverTicks--;

		// покачивание камеры от алкоголя
		var player = client.player;
		if (player == null || !ClientState.active) {
			appliedYawOffset = 0;
			appliedPitchOffset = 0;
			return;
		}
		float drunk = ClientState.drunkenness / 100f;
		if (drunk > 0.15f && ClientState.blackoutTicks <= 0) {
			swayPhase += 0.045f + drunk * 0.06f;
			float strength = (drunk - 0.15f) * 14f;
			float targetYaw = (float) Math.sin(swayPhase) * strength;
			float targetPitch = (float) Math.cos(swayPhase * 1.7f) * strength * 0.5f;
			player.setYRot(player.getYRot() + targetYaw - appliedYawOffset);
			player.setXRot(player.getXRot() + targetPitch - appliedPitchOffset);
			appliedYawOffset = targetYaw;
			appliedPitchOffset = targetPitch;
		} else if (appliedYawOffset != 0 || appliedPitchOffset != 0) {
			player.setYRot(player.getYRot() - appliedYawOffset);
			player.setXRot(player.getXRot() - appliedPitchOffset);
			appliedYawOffset = 0;
			appliedPitchOffset = 0;
		}
	}

	public static void render(GuiGraphicsExtractor g, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !ClientState.active) return;

		int screenW = g.guiWidth();
		int screenH = g.guiHeight();
		var font = mc.font;

		// === полная отключка ===
		if (ClientState.blackoutTicks > 0 && ClientState.gameOverTicks <= 0) {
			g.fill(0, 0, screenW, screenH, 0xFF000000);
			drawCentered(g, font, Component.literal("Зачем я набухался.."), screenW / 2, screenH / 2, 0xFFDDDDDD);
			return;
		}

		// === GAME OVER: печь погасла ===
		if (ClientState.gameOverTicks > 0) {
			g.fill(0, 0, screenW, screenH, 0xF0000000);
			drawCentered(g, font, Component.literal("GAME OVER. В баньке -30°"), screenW / 2, screenH / 2 - 10, 0xFF66CCFF);
			drawCentered(g, font, Component.literal("Все уснули..."), screenW / 2, screenH / 2 + 12, 0xFFAAAAAA);
			return;
		}

		float drunk = ClientState.drunkenness / 100f;
		float pressure = ClientState.pressure / 100f;

		// === краснота экрана от жара ===
		if (pressure > 0.35f) {
			int alpha = (int) (Math.min(1f, (pressure - 0.35f) / 0.65f) * 110) << 24;
			g.fillGradient(0, 0, screenW, screenH, alpha | 0x00B00000, alpha | 0x00400000);
		}

		// === темнота по краям от опьянения + двоение (белочка) ===
		if (drunk > 0.2f) {
			int dark = (int) ((drunk - 0.2f) * 90) << 24;
			g.fillGradient(0, 0, screenW, screenH / 4, dark, 0x00000000);
			g.fillGradient(0, screenH, screenW, screenH - screenH / 4, dark, 0x00000000);
			if (drunk > 0.85f) {
				int blink = 40 + (int) (30 * Math.sin(System.currentTimeMillis() / 180.0));
				g.fill(0, 0, screenW, screenH, (blink / 3) << 24);
				drawCentered(g, font, Component.literal("белочка..."), screenW / 2, screenH / 3, 0x60FFFFFF);
			}
		}

		// === глюки от сигарет ===
		if (glitchFlash > 0) {
			for (int i = 0; i < 6; i++) {
				int x = RANDOM.nextInt(Math.max(1, screenW));
				int y = RANDOM.nextInt(Math.max(1, screenH));
				int w = 20 + RANDOM.nextInt(90);
				int h = 3 + RANDOM.nextInt(10);
				int color = RANDOM.nextInt(0xFFFFFF) | 0x70000000;
				g.fill(x, y, x + w, y + h, color);
			}
			drawCentered(g, font, Component.literal("..."), screenW / 2, screenH / 2 + 40, 0x80FFFFFF);
		}

		renderBars(g, font, screenW, screenH);
	}

	private static void drawCentered(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font,
									 Component text, int centerX, int y, int color) {
		g.text(font, text, centerX - font.width(text) / 2, y, color);
	}

	private static void renderBars(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font,
								   int screenW, int screenH) {
		// древнерусский стиль: тёмное дерево со светлой каймой
		int x = 8;
		int y = screenH - 40;
		int width = 110;
		int height = 9;

		drawBar(g, font, x, y, width, height,
				1f - ClientState.drunkenness / 100f,
				0xFF4A2C14, 0xFF8FBC6B, "Трезвость");
		drawBar(g, font, x, y + 14, width, height,
				ClientState.pressure / 100f,
				0xFF4A2C14, 0xFFD1493A, "Давление");

		if (ClientState.role == PlayerRole.IVAN && ClientState.coalCount > 0) {
			Component coal = Component.literal("Угольки: " + ClientState.coalCount + "/10");
			g.text(font, coal, x, y - 12, 0xFFCCCCCC);
		}
	}

	private static void drawBar(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font,
								int x, int y, int w, int h,
								float fill, int bgColor, int fgColor, String label) {
		// рамка
		g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF2B1A0D);
		g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFFC9A876);
		// фон
		g.fill(x, y, x + w, y + h, bgColor);
		// заливка
		int fillW = (int) (w * Math.max(0, Math.min(1, fill)));
		g.fill(x, y, x + fillW, y + h, fgColor);
		// текстура "дерева": вертикальные полосы
		for (int i = 0; i < w; i += 6) {
			g.fill(x + i, y, x + i + 1, y + h, 0x22000000);
		}
		g.text(font, label, x + w + 6, y, 0xFFFFFFFF);
	}
}
