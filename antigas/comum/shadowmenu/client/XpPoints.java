package shadowmenu.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

import shadowmenu.client.compat.Gfx;

/** O número por cima da barra de XP em pontos, no lugar do nível. */
final class XpPoints {
	private static final int ORIGINAL_COLOR = 0xFF80FF20;
	/** Espaço entre os corações e a comida. */
	private static final int GAP = 20;

	private XpPoints() {
	}

	static boolean enabled() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		return config.enabled && config.xpPoints;
	}

	static void draw(DrawContext graphics) {
		MinecraftClient client = MinecraftClient.getInstance();
		ClientPlayerEntity player = client.player;

		if (!enabled() || player == null || client.options.hudHidden || client.interactionManager == null || !client.interactionManager.hasExperienceBar() || client.getCameraEntity() != player) {
			return;
		}

		int points = total(player.experienceLevel) + Math.round(player.experienceProgress * player.getNextLevelExperience());

		if (points <= 0) {
			return;
		}

		// No mesmo sítio e com o mesmo contorno do nível.
		TextRenderer font = client.textRenderer;
		String text = Integer.toString(points);
		int width = font.getWidth(text);
		// Com 4 ou mais algarismos encolhe, para não tapar os corações nem a comida.
		float scale = Math.max(0.5f, Math.min(1.0f, (float) GAP / width));
		Gfx.push(graphics);
		Gfx.translate(graphics, graphics.getScaledWindowWidth() / 2.0f, graphics.getScaledWindowHeight() - 31.5f);
		Gfx.scale(graphics, scale, scale);
		Gfx.translate(graphics, -width / 2, -3.5f);
		graphics.drawText(font, text, 1, 0, 0xFF000000, false);
		graphics.drawText(font, text, -1, 0, 0xFF000000, false);
		graphics.drawText(font, text, 0, 1, 0xFF000000, false);
		graphics.drawText(font, text, 0, -1, 0xFF000000, false);
		graphics.drawText(font, text, 0, 0, ShadowMenuConfig.get().xpColor.color(ORIGINAL_COLOR), false);
		Gfx.pop(graphics);
	}

	/**
	 * Pontos para chegar a um nível a partir do zero. O total que o jogo guarda não serve,
	 * porque não desce quando se gastam níveis a encantar.
	 */
	static int total(int level) {
		long square = (long) level * level;
		long points = level <= 16 ? square + 6L * level : level <= 31 ? (5 * square - 81L * level + 720) / 2 : (9 * square - 325L * level + 4440) / 2;
		return (int) Math.min(points, Integer.MAX_VALUE / 2);
	}
}
