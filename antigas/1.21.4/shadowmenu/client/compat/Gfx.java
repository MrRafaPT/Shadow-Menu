package shadowmenu.client.compat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

/** Desenho no ecrã, com as diferenças entre versões do jogo num só sítio. */
public final class Gfx {
	private Gfx() {
	}

	public static void push(DrawContext graphics) {
		graphics.getMatrices().push();
	}

	public static void pop(DrawContext graphics) {
		graphics.getMatrices().pop();
	}

	public static void translate(DrawContext graphics, float x, float y) {
		graphics.getMatrices().translate(x, y, 0.0f);
	}

	public static void scale(DrawContext graphics, float x, float y) {
		graphics.getMatrices().scale(x, y, 1.0f);
	}

	public static void outline(DrawContext graphics, int x, int y, int width, int height, int color) {
		graphics.drawBorder(x, y, width, height, color);
	}

	public static void sprite(DrawContext graphics, Identifier sprite, int x, int y, int width, int height, int color) {
		graphics.drawGuiTexture(RenderLayer::getGuiTextured, sprite, x, y, width, height, color);
	}

	/** Um pedaço de uma textura solta, com cor. */
	public static void texture(DrawContext graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int regionWidth, int regionHeight, int textureWidth, int textureHeight, int color) {
		graphics.drawTexture(RenderLayer::getGuiTextured, texture, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, color);
	}

	/** A textura inteira esticada ao tamanho pedido. */
	public static void stretched(DrawContext graphics, Identifier texture, int x, int y, int width, int height) {
		graphics.drawTexture(RenderLayer::getGuiTextured, texture, x, y, 0.0f, 0.0f, width, height, 1, 1, 1, 1);
	}
}
