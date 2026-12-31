package shadowmenu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Contorno dourado na barra de comida, do tamanho da saturação que resta. */
public final class Saturation {
	private static final int COLOR = 0xFFFFD23C;

	private Saturation() {
	}

	/** Num servidor o valor só chega quando a vida ou a fome mudam; no próprio mundo lê-se o certo. */
	private static float value(Player player) {
		IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
		ServerPlayer own = server == null ? null : server.getPlayerList().getPlayer(player.getUUID());
		return (own == null ? player : own).getFoodData().getSaturationLevel();
	}

	public static void draw(GuiGraphicsExtractor graphics, Player player, int top, int right) {
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled || !config.saturation) {
			return;
		}

		float saturation = value(player);
		var sprite = ShadowMenuClient.id("hud/food/" + (config.foodIcon == FoodIcon.ORIGINAL && config.foodColor.custom ? "drumstick" : config.foodIcon.key()) + "_saturation");

		for (int i = 0; i < 10; i++) {
			// Cada ícone vale 2 pontos e enche da direita para a esquerda, como a fome.
			int width = Math.min(9, (int) Math.ceil((saturation / 2.0f - i) * 9));

			if (width <= 0) {
				break;
			}

			int x = right - i * 8 - 9;
			graphics.enableScissor(x + 9 - width, top, x + 9, top + 9);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, top, 9, 9, COLOR);
			graphics.disableScissor();
		}
	}
}
