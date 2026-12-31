package shadowmenu.client.compat;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Desenho no ecrã, com as diferenças entre versões do jogo num só sítio. */
public final class Gfx {
	private Gfx() {
	}

	public static void push(DrawContext graphics) {
		graphics.getMatrices().pushMatrix();
	}

	public static void pop(DrawContext graphics) {
		graphics.getMatrices().popMatrix();
	}

	public static void translate(DrawContext graphics, float x, float y) {
		graphics.getMatrices().translate(x, y);
	}

	public static void scale(DrawContext graphics, float x, float y) {
		graphics.getMatrices().scale(x, y);
	}

	public static void outline(DrawContext graphics, int x, int y, int width, int height, int color) {
		graphics.drawStrokedRectangle(x, y, width, height, color);
	}

	public static void sprite(DrawContext graphics, Identifier sprite, int x, int y, int width, int height, int color) {
		graphics.drawGuiTexture(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, color);
	}

	/** Um pedaço de uma textura solta, com cor. */
	public static void texture(DrawContext graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int regionWidth, int regionHeight, int textureWidth, int textureHeight, int color) {
		graphics.drawTexture(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, color);
	}

	/** A textura inteira esticada ao tamanho pedido. */
	public static void stretched(DrawContext graphics, Identifier texture, int x, int y, int width, int height) {
		graphics.drawTexturedQuad(texture, x, y, x + width, y + height, 0.0f, 1.0f, 0.0f, 1.0f);
	}
}
