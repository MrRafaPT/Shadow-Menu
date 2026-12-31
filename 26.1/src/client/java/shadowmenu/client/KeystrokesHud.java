package shadowmenu.client;

import java.util.List;
import java.util.Locale;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import shadowmenu.client.ui.Ui;

/** Desenha as teclas e as estatísticas no ecrã. */
public final class KeystrokesHud {
	private static final int KEY = 22;
	private static final int GAP = 2;
	static final int WIDTH = KEY * 3 + GAP * 2;
	private static final int HALF = (WIDTH - GAP) / 2;
	private static final int MOUSE_ROW = 22;
	private static final int ROW = 18;
	static final int STAT_ROW = 14;
	static final int ALERT_WIDTH = 124;
	static final int ALERT_HEIGHT = 26;
	private static final float FADE_MS = 100.0f;

	private static final int W = 0, A = 1, S = 2, D = 3, LMB = 4, RMB = 5, SHIFT = 6, CTRL = 7;
	/** 0 = solta, 1 = carregada; anima a passagem entre as duas. */
	private static final float[] PRESS = new float[8];
	private static long lastFrame;

	private KeystrokesHud() {
	}

	static void extractHud(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled || client.player == null || client.options.hideGui
				|| client.debugEntries.isOverlayVisible() || client.screen instanceof MoveHudScreen) {
			return;
		}

		updatePresses(client, client.options);

		for (HudModule module : HudModule.values()) {
			if (module.settings().enabled) {
				extract(graphics, client, config, module);
			}
		}
	}

	static int keysHeight(ShadowMenuConfig config) {
		int height = KEY * 2 + GAP;
		if (config.showMouse) height += MOUSE_ROW + GAP;
		if (config.showShift || config.showCtrl) height += ROW + GAP;
		return height;
	}

	static void extract(GuiGraphicsExtractor graphics, Minecraft client, ShadowMenuConfig config, HudModule module) {
		float scale = module.settings().scale;
		graphics.pose().pushMatrix();
		graphics.pose().translate(module.left(graphics.guiWidth()), module.top(graphics.guiHeight()));
		graphics.pose().scale(scale, scale);

		switch (module) {
		case KEYS -> keys(graphics, client, config);
		case TPS -> {
			float tps = TpsTracker.tps(client);
			int color = tps < 0 ? 0xFFAAAAAA : tps >= 18.0f ? 0xFF55FF55 : tps >= 14.0f ? 0xFFFFFF55 : 0xFFFF5555;
			stat(graphics, client.font, config, "TPS", tps < 0 ? "--" : String.format(Locale.ROOT, "%.1f", tps), color);
		}
		case FPS -> stat(graphics, client.font, config, "FPS", Integer.toString(client.getFps()), 0xFFFFFFFF);
		case PING -> {
			int ping = ping(client);
			int color = ping < 0 ? 0xFFAAAAAA : ping < 80 ? 0xFF55FF55 : ping < 160 ? 0xFFFFFF55 : 0xFFFF5555;
			stat(graphics, client.font, config, "PING", ping < 0 ? "--" : ping + " ms", color);
		}
		case ALERTS -> alerts(graphics, client, config);
		case ARMOR -> ArmorHud.extract(graphics, client, config);
		}

		graphics.pose().popMatrix();
	}

	private static void alerts(GuiGraphicsExtractor graphics, Minecraft client, ShadowMenuConfig config) {
		List<ReachAlerts.Alert> alerts = client.screen instanceof MoveHudScreen ? List.of(ReachAlerts.example()) : ReachAlerts.visible();
		// Encostado ao fundo do ecrã, os alertas seguintes empilham para cima.
		int step = (ALERT_HEIGHT + GAP) * (config.alerts.anchorY == 1.0f ? -1 : 1);
		int y = 0;

		for (ReachAlerts.Alert alert : alerts) {
			alert(graphics, client.font, config, y, alert);
			y += step;
		}
	}

	private static void alert(GuiGraphicsExtractor graphics, Font font, ShadowMenuConfig config, int y, ReachAlerts.Alert alert) {
		// Um golpe só pode ser lag (amarelo); repetido já é suspeito (vermelho).
		int accent = alert.hits > 1 ? 0xFFFF5555 : 0xFFFFFF55;
		graphics.fill(0, y, ALERT_WIDTH, y + ALERT_HEIGHT, Math.round(255 * Math.max(0.6f, config.opacity)) << 24);
		graphics.fill(0, y, 3, y + ALERT_HEIGHT, accent);
		String title = Component.translatable("shadowmenu.alert.title", alert.name).getString() + (alert.hits > 1 ? " x" + alert.hits : "");
		String detail = Component.translatable("shadowmenu.alert.detail", String.format(Locale.ROOT, "%.1f", alert.distance), String.format(Locale.ROOT, "%.1f", alert.allowed)).getString();
		leftText(graphics, font, title, 8, y + 4, accent);
		leftText(graphics, font, detail, 8, y + 15, 0xFFFFFFFF);
	}

	private static void leftText(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color) {
		float scale = Math.min(1.0f, (ALERT_WIDTH - 12.0f) / Math.max(1, font.width(text)));
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y + 3.5f * (1.0f - scale));
		graphics.pose().scale(scale, scale);
		graphics.text(font, text, 0, 0, color, false);
		graphics.pose().popMatrix();
	}

	private static void keys(GuiGraphicsExtractor graphics, Minecraft client, ShadowMenuConfig config) {
		Options options = client.options;
		Font font = client.font;
		int y = 0;

		key(graphics, font, config, KEY + GAP, y, KEY, KEY, label(options.keyUp), PRESS[W]);
		y += KEY + GAP;
		key(graphics, font, config, 0, y, KEY, KEY, label(options.keyLeft), PRESS[A]);
		key(graphics, font, config, KEY + GAP, y, KEY, KEY, label(options.keyDown), PRESS[S]);
		key(graphics, font, config, (KEY + GAP) * 2, y, KEY, KEY, label(options.keyRight), PRESS[D]);
		y += KEY + GAP;

		if (config.showMouse) {
			mouse(graphics, font, config, 0, y, label(options.keyAttack), CpsCounter.attack(), PRESS[LMB]);
			mouse(graphics, font, config, HALF + GAP, y, label(options.keyUse), CpsCounter.use(), PRESS[RMB]);
			y += MOUSE_ROW + GAP;
		}

		// Se só uma das duas estiver ligada, ocupa a linha toda.
		if (config.showShift) {
			key(graphics, font, config, 0, y, config.showCtrl ? HALF : WIDTH, ROW, label(options.keyShift), PRESS[SHIFT]);
		}

		if (config.showCtrl) {
			int x = config.showShift ? HALF + GAP : 0;
			key(graphics, font, config, x, y, WIDTH - x, ROW, label(options.keySprint), PRESS[CTRL]);
		}
	}

	private static void mouse(GuiGraphicsExtractor graphics, Font font, ShadowMenuConfig config, int x, int y, String label, int cps, float press) {
		if (!config.showCps) {
			key(graphics, font, config, x, y, HALF, MOUSE_ROW, label, press);
			return;
		}

		int color = keyBox(graphics, config, x, y, HALF, MOUSE_ROW, press);
		fitText(graphics, font, label, x + HALF / 2.0f, y + 7.0f, HALF - 4, 1.0f, color);
		fitText(graphics, font, cps + " CPS", x + HALF / 2.0f, y + 16.5f, HALF - 4, 0.75f, color);
	}

	private static void key(GuiGraphicsExtractor graphics, Font font, ShadowMenuConfig config, int x, int y, int width, int height, String label, float press) {
		int color = keyBox(graphics, config, x, y, width, height, press);
		fitText(graphics, font, label, x + width / 2.0f, y + height / 2.0f, width - 4, 1.0f, color);
	}

	/** Desenha a caixa e devolve a cor do texto. */
	private static int keyBox(GuiGraphicsExtractor graphics, ShadowMenuConfig config, int x, int y, int width, int height, float press) {
		int background = Math.round(255 * lerp(press, config.opacity, Math.max(0.75f, config.opacity)));
		int accent = config.hudColor.color(0xFFFFFFFF);
		graphics.fill(x, y, x + width, y + height, background << 24 | Ui.mix(press, 0xFF000000, accent) & 0xFFFFFF);
		return Ui.mix(press, accent, contrast(accent));
	}

	/** Preto ou branco, o que se ler melhor em cima da cor. */
	private static int contrast(int color) {
		int luminance = (color >> 16 & 0xFF) * 299 + (color >> 8 & 0xFF) * 587 + (color & 0xFF) * 114;
		return luminance > 140_000 ? 0xFF000000 : 0xFFFFFFFF;
	}

	/** Texto centrado, encolhido se não couber na caixa. */
	private static void fitText(GuiGraphicsExtractor graphics, Font font, String text, float centerX, float centerY, int maxWidth, float maxScale, int color) {
		int width = font.width(text);
		float scale = Math.min(maxScale, (float) maxWidth / width);
		graphics.pose().pushMatrix();
		graphics.pose().translate(centerX, centerY);
		graphics.pose().scale(scale, scale);
		graphics.pose().translate(-(width - 1) / 2.0f, -3.5f);
		graphics.text(font, text, 0, 0, color, false);
		graphics.pose().popMatrix();
	}

	private static void stat(GuiGraphicsExtractor graphics, Font font, ShadowMenuConfig config, String name, String value, int color) {
		graphics.fill(0, 0, WIDTH, STAT_ROW, Math.round(255 * config.opacity) << 24);
		graphics.text(font, name, 4, 3, config.hudColor.color(0xFFFFFFFF), false);
		graphics.text(font, value, WIDTH - 3 - font.width(value), 3, color, false);
	}

	static void updatePresses(Minecraft client, Options options) {
		long now = System.nanoTime();
		float step = Math.min(1.0f, (now - lastFrame) / 1_000_000.0f / FADE_MS);
		lastFrame = now;
		// Com o chat ou um menu aberto, escrever não conta como carregar nas teclas de jogo.
		boolean active = client.screen == null || client.screen instanceof MoveHudScreen;
		KeyMapping[] keys = {options.keyUp, options.keyLeft, options.keyDown, options.keyRight,
				options.keyAttack, options.keyUse, options.keyShift, options.keySprint};

		for (int i = 0; i < keys.length; i++) {
			PRESS[i] = active && isPhysicallyDown(client, keys[i]) ? 1.0f : Math.max(0.0f, PRESS[i] - step);
		}
	}

	/** Estado real da tecla, para funcionar também com agachar/correr em modo "alternar". */
	private static boolean isPhysicallyDown(Minecraft client, KeyMapping mapping) {
		InputConstants.Key key = KeyMappingHelper.getBoundKeyOf(mapping);

		if (key.getValue() < 0) {
			return false;
		}

		return switch (key.getType()) {
		case KEYSYM -> InputConstants.isKeyDown(client.getWindow(), key.getValue());
		case MOUSE -> GLFW.glfwGetMouseButton(client.getWindow().handle(), key.getValue()) == GLFW.GLFW_PRESS;
		case SCANCODE -> mapping.isDown();
		};
	}

	private static String label(KeyMapping mapping) {
		InputConstants.Key key = KeyMappingHelper.getBoundKeyOf(mapping);

		if (key.getValue() < 0) {
			return "-";
		}

		if (key.getType() == InputConstants.Type.MOUSE) {
			return switch (key.getValue()) {
			case GLFW.GLFW_MOUSE_BUTTON_LEFT -> "L";
			case GLFW.GLFW_MOUSE_BUTTON_RIGHT -> "R";
			case GLFW.GLFW_MOUSE_BUTTON_MIDDLE -> "M";
			default -> "M" + (key.getValue() + 1);
			};
		}

		return switch (key.getValue()) {
		case GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT -> "Shift";
		case GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL -> "Ctrl";
		case GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT -> "Alt";
		default -> mapping.getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT);
		};
	}

	private static int ping(Minecraft client) {
		if (client.player == null || client.getConnection() == null) {
			return -1;
		}

		PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
		return info == null ? -1 : info.getLatency();
	}

	private static float lerp(float amount, float from, float to) {
		return from + (to - from) * amount;
	}
}
