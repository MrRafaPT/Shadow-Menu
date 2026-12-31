package shadowmenu.client;

import java.util.function.BooleanSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;

/** O número por cima da barra de XP em pontos, no lugar do nível. */
final class XpPoints {
	private static final int ORIGINAL_COLOR = 0xFF80FF20;
	/** Espaço entre os corações e a comida. */
	private static final int GAP = 20;
	private static final String SHARED = "shadowmenu:hides_level";

	private XpPoints() {
	}

	/**
	 * Esconde o nível do jogo quando a opção está ligada. O jogo só se altera uma vez: as versões
	 * trocadas depois só mudam a resposta partilhada, senão ficava uma camada por cada troca.
	 */
	static void start() {
		boolean first = FabricLoader.getInstance().getObjectShare().get(SHARED) == null;
		FabricLoader.getInstance().getObjectShare().put(SHARED, (BooleanSupplier) XpPoints::enabled);

		if (first) {
			HudElementRegistry.replaceElement(VanillaHudElements.EXPERIENCE_LEVEL, original -> (graphics, delta) -> {
				if (!((BooleanSupplier) FabricLoader.getInstance().getObjectShare().get(SHARED)).getAsBoolean()) {
					original.extractRenderState(graphics, delta);
				}
			});
		}
	}

	private static boolean enabled() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		return config.enabled && config.xpPoints;
	}

	static void draw(GuiGraphicsExtractor graphics) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (!enabled() || player == null || client.options.hideGui || client.gameMode == null || !client.gameMode.hasExperience() || client.getCameraEntity() != player) {
			return;
		}

		int points = total(player.experienceLevel) + Math.round(player.experienceProgress * player.getXpNeededForNextLevel());

		if (points <= 0) {
			return;
		}

		// No mesmo sítio e com o mesmo contorno do nível.
		Font font = client.font;
		String text = Integer.toString(points);
		int width = font.width(text);
		// Com 4 ou mais algarismos encolhe, para não tapar os corações nem a comida.
		float scale = Math.max(0.5f, Math.min(1.0f, (float) GAP / width));
		graphics.pose().pushMatrix();
		graphics.pose().translate(graphics.guiWidth() / 2.0f, graphics.guiHeight() - 31.5f);
		graphics.pose().scale(scale, scale);
		graphics.pose().translate(-width / 2, -3.5f);
		graphics.text(font, text, 1, 0, 0xFF000000, false);
		graphics.text(font, text, -1, 0, 0xFF000000, false);
		graphics.text(font, text, 0, 1, 0xFF000000, false);
		graphics.text(font, text, 0, -1, 0xFF000000, false);
		graphics.text(font, text, 0, 0, ShadowMenuConfig.get().xpColor.color(ORIGINAL_COLOR), false);
		graphics.pose().popMatrix();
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
