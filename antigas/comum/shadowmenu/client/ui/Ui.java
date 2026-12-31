package shadowmenu.client.ui;

import net.minecraft.text.Style;
import java.util.function.UnaryOperator;
import shadowmenu.client.compat.Compat;
import net.minecraft.client.util.Window;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import shadowmenu.client.ShadowMenuClient;
import shadowmenu.client.compat.Gfx;

/** Cores, letra e formas arredondadas do menu próprio. */
public final class Ui {
	public static final int PANEL = 0xFF131118;
	public static final int LINE = 0xFF231F2D;
	public static final int CARD = 0xFF1B1822;
	public static final int CARD_HOVER = 0xFF24202E;
	public static final int TRACK = 0xFF3A344A;
	public static final int ACCENT = 0xFF8F5BFF;
	public static final int ACCENT_HOVER = 0xFFA47AFF;
	public static final int TEXT = 0xFFF3F0FA;
	public static final int MUTED = 0xFFA39CB5;
	public static final int WHITE = 0xFFFFFFFF;

	private static final Identifier CIRCLE = ShadowMenuClient.id("textures/gui/circle.png");
	private static final int CIRCLE_SIZE = 64;
	private static final int MAX_DENSITY = 8;

	public enum Type {
		BODY("body"), BOLD("bold"), SMALL("small"), TITLE("title");

		/** Uma por cada meio pixel de densidade. */
		@SuppressWarnings("unchecked")
		private final UnaryOperator<Style>[] fonts = new UnaryOperator[MAX_DENSITY * 2 + 1];

		Type(String name) {
			for (int i = 2; i <= MAX_DENSITY * 2; i++) {
				this.fonts[i] = Compat.font(ShadowMenuClient.id(name + "_" + i / 2 + (i % 2 == 0 ? "" : "_5")));
			}
		}
	}

	/** Pixéis do ecrã por unidade do menu, de meio em meio, para a letra ficar nítida. */
	private static float density = 3;

	private Ui() {
	}

	/** Onde o menu fica no ecrã, seja qual for a escala de interface do jogo. */
	public record Frame(float x, float y, float scale) {
		public void push(DrawContext graphics) {
			Gfx.push(graphics);
			Gfx.translate(graphics, this.x, this.y);
			Gfx.scale(graphics, this.scale, this.scale);
		}

		public double localX(double mouseX) {
			return (mouseX - this.x) / this.scale;
		}

		public double localY(double mouseY) {
			return (mouseY - this.y) / this.scale;
		}
	}

	/** Centra uma caixa no ecrã; com {@code top} >= 0 fica a essa distância do topo. */
	public static Frame frame(int width, int height, int fitWidth, int fitHeight, int top) {
		return frame(width, height, fitWidth, fitHeight, top, 1.0f);
	}

	public static Frame frame(int width, int height, int fitWidth, int fitHeight, int top, float size) {
		Window window = MinecraftClient.getInstance().getWindow();
		int screenWidth = window.getFramebufferWidth();
		int screenHeight = window.getFramebufferHeight();
		int fit = Math.clamp(Math.min(screenWidth / fitWidth, screenHeight / fitHeight), 1, MAX_DENSITY);
		density = Math.max(2, Math.round(fit * 2 * size)) / 2.0f;
		float gui = (float) window.getScaleFactor();
		int x = Math.round((screenWidth - width * density) / 2);
		int y = Math.round(top >= 0 ? top * density : (screenHeight - height * density) / 2);
		return new Frame(x / gui, y / gui, density / gui);
	}

	public static Text styled(Type type, String text) {
		return Text.literal(text).styled(type.fonts[Math.round(density * 2)]);
	}

	public static int width(Type type, String text) {
		return MinecraftClient.getInstance().textRenderer.getWidth(styled(type, text));
	}

	public static void text(DrawContext graphics, Type type, String text, int x, int y, int color) {
		// Com densidade a meio (2,5), acerta a letra ao pixel mais próximo.
		Gfx.push(graphics);
		Gfx.translate(graphics, Math.round(x * density) / density - x, Math.round(y * density) / density - y);
		graphics.drawText(MinecraftClient.getInstance().textRenderer, styled(type, text), x, y, color, false);
		Gfx.pop(graphics);
	}

	/** Título grande, com a letra desenhada já ao dobro do tamanho. */
	public static void big(DrawContext graphics, String text, int x, int y, int color) {
		int index = Math.min(MAX_DENSITY * 2, Math.round(density * 4));
		Text styled = Text.literal(text).styled(Type.TITLE.fonts[index]);
		Gfx.push(graphics);
		Gfx.translate(graphics, x, y);
		Gfx.scale(graphics, 2, 2);
		graphics.drawText(MinecraftClient.getInstance().textRenderer, styled, 0, 0, color, false);
		Gfx.pop(graphics);
	}

	public static void centered(DrawContext graphics, Type type, String text, int centerX, int y, int color) {
		text(graphics, type, text, centerX - width(type, text) / 2, y, color);
	}

	public static void right(DrawContext graphics, Type type, String text, int right, int y, int color) {
		text(graphics, type, text, right - width(type, text), y, color);
	}

	/** Texto cortado com reticências se não couber. */
	public static void fit(DrawContext graphics, Type type, String text, int x, int y, int maxWidth, int color) {
		if (width(type, text) > maxWidth) {
			int length = text.length();

			while (length > 0 && width(type, text.substring(0, length).stripTrailing() + "…") > maxWidth) {
				length--;
			}

			text = text.substring(0, length).stripTrailing() + "…";
		}

		text(graphics, type, text, x, y, color);
	}

	public static void round(DrawContext graphics, int x, int y, int width, int height, int radius, int color) {
		round(graphics, x, y, width, height, radius, radius, color);
	}

	/** Retângulo arredondado, com raio próprio à esquerda e à direita. */
	public static void round(DrawContext graphics, int x, int y, int width, int height, int left, int right, int color) {
		graphics.fill(x + left, y, x + width - right, y + height, color);

		if (left > 0) {
			corner(graphics, x, y, left, 0, 0, color);
			corner(graphics, x, y + height - left, left, 0, 1, color);
			graphics.fill(x, y + left, x + left, y + height - left, color);
		}

		if (right > 0) {
			corner(graphics, x + width - right, y, right, 1, 0, color);
			corner(graphics, x + width - right, y + height - right, right, 1, 1, color);
			graphics.fill(x + width - right, y + right, x + width, y + height - right, color);
		}
	}

	private static void corner(DrawContext graphics, int x, int y, int radius, int u, int v, int color) {
		int half = CIRCLE_SIZE / 2;
		Gfx.texture(graphics, CIRCLE, x, y, u * half, v * half, radius, radius, half, half, CIRCLE_SIZE, CIRCLE_SIZE, color);
	}

	public static int mix(float amount, int from, int to) {
		int result = 0;

		for (int shift = 0; shift < 32; shift += 8) {
			int a = from >>> shift & 0xFF;
			int b = to >>> shift & 0xFF;
			result |= Math.round(a + (b - a) * amount) << shift;
		}

		return result;
	}

	/** Aproxima um valor do alvo ao longo do tempo, para as animações. */
	public static final class Fade {
		private float value;
		private long last = System.nanoTime();

		public Fade(boolean on) {
			this.value = on ? 1.0f : 0.0f;
		}

		public float update(boolean on) {
			long now = System.nanoTime();
			float step = (now - this.last) / 140_000_000.0f;
			this.last = now;
			this.value = Math.clamp(this.value + (on ? step : -step), 0.0f, 1.0f);
			return this.value * this.value * (3.0f - 2.0f * this.value);
		}
	}
}
