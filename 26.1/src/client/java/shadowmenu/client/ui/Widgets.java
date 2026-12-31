package shadowmenu.client.ui;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.DoubleToIntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Botões, interruptores e barras do menu próprio. */
public final class Widgets {
	private Widgets() {
	}

	/** Linha simples: fundo só com o rato por cima, e um traço fino a separar da seguinte. */
	public static void row(GuiGraphicsExtractor graphics, int x, int y, int width, int height, float hover) {
		graphics.fill(x + 8, y + height, x + width - 8, y + height + 1, Ui.LINE);

		if (hover > 0) {
			Ui.round(graphics, x, y, width, height, 6, Ui.mix(hover, Ui.PANEL, Ui.CARD));
		}
	}

	private abstract static class Base extends AbstractWidget {
		final Ui.Fade hover = new Ui.Fade(false);

		Base(int x, int y, int width, int height, String label) {
			super(x, y, width, height, Component.literal(label));
		}

		String label() {
			return this.getMessage().getString();
		}

		float hover() {
			return this.hover.update(this.isHovered() || this.isFocused());
		}

		abstract void activate();

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			this.activate();
		}

		@Override
		public boolean keyPressed(KeyEvent event) {
			if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER || event.key() == GLFW.GLFW_KEY_SPACE) {
				this.activate();
				return true;
			}

			return false;
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {
			this.defaultButtonNarrationText(output);
		}
	}

	/** Cartão com nome, descrição e interruptor. O cartão todo é clicável. */
	public static final class Toggle extends Base {
		private static final int SWITCH_WIDTH = 20;
		private static final int SWITCH_HEIGHT = 10;
		private final String description;
		private final int textWidth;
		private final BooleanSupplier getter;
		private final Consumer<Boolean> setter;
		private final Ui.Fade fade;

		public Toggle(int x, int y, int width, int height, String label, String description, int textWidth, BooleanSupplier getter, Consumer<Boolean> setter) {
			super(x, y, width, height, label);
			this.description = description;
			this.textWidth = textWidth;
			this.getter = getter;
			this.setter = setter;
			this.fade = new Ui.Fade(getter.getAsBoolean());
		}

		/** Texto a mostrar no rodapé enquanto esta linha está apontada. */
		public String hint() {
			return this.isHovered() || this.isFocused() ? this.description : null;
		}

		@Override
		void activate() {
			this.setter.accept(!this.getter.getAsBoolean());
		}

		@Override
		protected net.minecraft.network.chat.MutableComponent createNarrationMessage() {
			return Component.translatable(this.getter.getAsBoolean() ? "shadowmenu.state.on" : "shadowmenu.state.off", this.getMessage());
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			int x = this.getX();
			int y = this.getY();
			row(graphics, x, y, this.width, this.height, this.hover());
			Ui.fit(graphics, Ui.Type.BODY, this.label(), x + 8, y + this.height / 2 - 4, this.textWidth, Ui.TEXT);

			float on = this.fade.update(this.getter.getAsBoolean());
			int switchX = x + this.width - SWITCH_WIDTH - 8;
			int switchY = y + (this.height - SWITCH_HEIGHT) / 2;
			Ui.round(graphics, switchX, switchY, SWITCH_WIDTH, SWITCH_HEIGHT, SWITCH_HEIGHT / 2, Ui.mix(on, Ui.TRACK, Ui.ACCENT));
			graphics.pose().pushMatrix();
			graphics.pose().translate(on * (SWITCH_WIDTH - SWITCH_HEIGHT), 0);
			Ui.round(graphics, switchX + 2, switchY + 2, SWITCH_HEIGHT - 4, SWITCH_HEIGHT - 4, SWITCH_HEIGHT / 2 - 2, Ui.WHITE);
			graphics.pose().popMatrix();
		}
	}

	/** Barra de 0 a 1 com o valor em percentagem à direita. */
	public static final class Slider extends Base {
		private static final int VALUE_WIDTH = 26;
		private final DoubleSupplier getter;
		private final DoubleConsumer setter;
		private final double min;
		private final double max;

		public Slider(int x, int y, int width, int height, String label, double min, double max, DoubleSupplier getter, DoubleConsumer setter) {
			super(x, y, width, height, label);
			this.min = min;
			this.max = max;
			this.getter = getter;
			this.setter = setter;
		}

		private void set(double value) {
			this.setter.accept(Math.round(Math.clamp(value, this.min, this.max) * 20.0) / 20.0);
		}

		private void setFromMouse(double mouseX) {
			this.set(this.min + Math.clamp((mouseX - this.getX() - 4) / (this.trackWidth() - 8), 0.0, 1.0) * (this.max - this.min));
		}

		private int trackWidth() {
			return this.width - VALUE_WIDTH;
		}

		@Override
		void activate() {
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			this.setFromMouse(event.x());
		}

		@Override
		protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
			this.setFromMouse(event.x());
		}

		@Override
		public boolean keyPressed(KeyEvent event) {
			if (event.key() == GLFW.GLFW_KEY_LEFT || event.key() == GLFW.GLFW_KEY_RIGHT) {
				this.set(this.getter.getAsDouble() + (event.key() == GLFW.GLFW_KEY_LEFT ? -0.05 : 0.05));
				return true;
			}

			return false;
		}

		private String percent() {
			return Math.round(this.getter.getAsDouble() * 100) + "%";
		}

		@Override
		protected net.minecraft.network.chat.MutableComponent createNarrationMessage() {
			return Component.literal(this.label() + ": " + this.percent());
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			int centerY = this.getY() + this.height / 2;
			float amount = (float) ((this.getter.getAsDouble() - this.min) / (this.max - this.min));
			int knob = this.getX() + 4 + Math.round(amount * (this.trackWidth() - 8));
			int accent = Ui.mix(this.hover(), Ui.ACCENT, Ui.ACCENT_HOVER);
			Ui.round(graphics, this.getX(), centerY - 2, this.trackWidth(), 4, 2, Ui.TRACK);
			Ui.round(graphics, this.getX(), centerY - 2, Math.max(4, knob - this.getX()), 4, 2, accent);
			Ui.round(graphics, knob - 4, centerY - 4, 8, 8, 4, Ui.WHITE);
			Ui.right(graphics, Ui.Type.SMALL, this.percent(), this.getX() + this.width, centerY - 4, Ui.MUTED);
		}
	}

	/** Entrada da barra lateral. */
	public static final class Tab extends Base {
		private final BooleanSupplier selected;
		private final Runnable action;
		private final Ui.Fade fade;

		public Tab(int x, int y, int width, int height, String label, BooleanSupplier selected, Runnable action) {
			super(x, y, width, height, label);
			this.selected = selected;
			this.action = action;
			this.fade = new Ui.Fade(selected.getAsBoolean());
		}

		@Override
		void activate() {
			this.action.run();
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			float on = this.fade.update(this.selected.getAsBoolean());
			int text = Ui.mix(Math.max(on, this.hover() * 0.6f), Ui.MUTED, Ui.TEXT);
			int bar = Math.round(on * 10);

			if (bar > 0) {
				graphics.fill(this.getX(), this.getY() + (this.height - bar) / 2, this.getX() + 2, this.getY() + (this.height + bar) / 2, Ui.ACCENT);
			}

			Ui.text(graphics, Ui.Type.BODY, this.label(), this.getX() + 10, this.getY() + this.height / 2 - 4, text);
		}
	}

	/** Botão de ação cheio. */
	public static final class Action extends Base {
		private final Runnable action;
		private final boolean primary;

		public Action(int x, int y, int width, int height, String label, boolean primary, Runnable action) {
			super(x, y, width, height, label);
			this.action = action;
			this.primary = primary;
		}

		@Override
		void activate() {
			this.action.run();
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			int color = this.primary ? Ui.mix(this.hover(), Ui.ACCENT, Ui.ACCENT_HOVER) : Ui.mix(this.hover(), this.label().length() == 1 ? Ui.PANEL : Ui.CARD, Ui.CARD_HOVER);
			boolean icon = this.label().length() == 1;
			Ui.round(graphics, this.getX(), this.getY(), this.width, this.height, 6, color);
			Ui.centered(graphics, icon ? Ui.Type.TITLE : Ui.Type.BODY, this.label(), this.getX() + this.width / 2, this.getY() + this.height / 2 - 4, icon ? Ui.mix(this.hover(), Ui.MUTED, Ui.TEXT) : Ui.TEXT);
		}
	}

	/** Linha com a tecla de um atalho; clicar põe-na à espera de outra. */
	public static final class KeyButton extends Base {
		private final Supplier<String> key;
		private final BooleanSupplier listening;
		private final Runnable action;

		public KeyButton(int x, int y, int width, int height, String label, Supplier<String> key, BooleanSupplier listening, Runnable action) {
			super(x, y, width, height, label);
			this.key = key;
			this.listening = listening;
			this.action = action;
		}

		@Override
		void activate() {
			this.action.run();
		}

		@Override
		protected net.minecraft.network.chat.MutableComponent createNarrationMessage() {
			return Component.literal(this.label() + ": " + this.key.get());
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			row(graphics, this.getX(), this.getY(), this.width, this.height, this.hover());
			Ui.fit(graphics, Ui.Type.BODY, this.label(), this.getX() + 8, this.getY() + this.height / 2 - 4, this.width - 110, Ui.TEXT);
			String text = this.key.get();
			int chip = Ui.width(Ui.Type.SMALL, text) + 12;
			int x = this.getX() + this.width - 8 - chip;
			int y = this.getY() + this.height / 2 - 7;
			Ui.round(graphics, x, y, chip, 14, 4, this.listening.getAsBoolean() ? Ui.ACCENT : Ui.CARD_HOVER);
			Ui.text(graphics, Ui.Type.SMALL, text, x + 6, y + 3, Ui.TEXT);
		}
	}

	/** Botão do menu inicial, com o texto à esquerda. Sem ação fica apagado. */
	public static final class MenuButton extends Base {
		private final String detail;
		private final boolean primary;
		private final Runnable action;

		public MenuButton(int x, int y, int width, int height, String label, String detail, boolean primary, Runnable action) {
			super(x, y, width, height, label);
			this.detail = detail;
			this.primary = primary;
			this.action = action;
			this.active = action != null;
		}

		@Override
		void activate() {
			if (this.action != null) {
				this.action.run();
			}
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			float hover = this.active ? this.hover() : 0;
			int x = this.getX();
			int y = this.getY();
			Ui.round(graphics, x, y, this.width, this.height, 6, this.primary ? Ui.mix(hover, Ui.ACCENT, Ui.ACCENT_HOVER) : Ui.mix(hover, 0xD81B1822, 0xF0322B42));
			int text = this.active ? Ui.TEXT : Ui.MUTED;

			if (this.detail == null) {
				Ui.fit(graphics, Ui.Type.BODY, this.label(), x + 10, y + this.height / 2 - 4, this.width - 16, text);
			} else {
				Ui.fit(graphics, Ui.Type.SMALL, this.active ? this.detail : this.label(), x + 10, y + 6, this.width - 20, this.primary ? 0xFFE4D8FF : Ui.MUTED);
				Ui.fit(graphics, this.active ? Ui.Type.BOLD : Ui.Type.SMALL, this.active ? this.label() : this.detail, x + 10, y + 17, this.width - 20, text);
			}
		}
	}

	/** Escolhe que cor se está a editar; mostra a cor atual. */
	public static final class ColorTab extends Base {
		private final BooleanSupplier selected;
		private final IntSupplier color;
		private final Runnable action;

		public ColorTab(int x, int y, int width, int height, String label, BooleanSupplier selected, IntSupplier color, Runnable action) {
			super(x, y, width, height, label);
			this.selected = selected;
			this.color = color;
			this.action = action;
		}

		@Override
		void activate() {
			this.action.run();
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			boolean active = this.selected.getAsBoolean();
			float hover = this.hover();

			if (active) {
				Ui.round(graphics, this.getX() + this.width / 2 - 8, this.getY() + this.height - 2, 16, 2, 1, Ui.ACCENT);
			}

			Ui.round(graphics, this.getX() + this.width / 2 - 5, this.getY() + 5, 10, 10, 5, this.color.getAsInt());
			Ui.centered(graphics, Ui.Type.SMALL, this.label(), this.getX() + this.width / 2, this.getY() + 18, active ? Ui.TEXT : Ui.mix(hover, Ui.MUTED, Ui.TEXT));
		}
	}

	/** Bolinha com uma cor pronta a usar. */
	public static final class Swatch extends Base {
		private final int color;
		private final Runnable action;

		public Swatch(int x, int y, int size, String label, int color, Runnable action) {
			super(x, y, size, size, label);
			this.color = color;
			this.action = action;
		}

		@Override
		void activate() {
			this.action.run();
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			int inset = 2 - Math.round(this.hover() * 2);
			int size = this.width - inset * 2;
			Ui.round(graphics, this.getX() + inset, this.getY() + inset, size, size, size / 2, this.color);
		}
	}

	/** Barra com um degradê de cores. */
	public static final class GradientSlider extends Base {
		private final DoubleSupplier getter;
		private final DoubleConsumer setter;
		private final DoubleToIntFunction gradient;

		public GradientSlider(int x, int y, int width, int height, String label, DoubleSupplier getter, DoubleConsumer setter, DoubleToIntFunction gradient) {
			super(x, y, width, height, label);
			this.getter = getter;
			this.setter = setter;
			this.gradient = gradient;
		}

		@Override
		void activate() {
		}

		private void setFromMouse(double mouseX) {
			this.setter.accept(Math.clamp((mouseX - this.getX() - 5) / (this.width - 10), 0.0, 1.0));
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			this.setFromMouse(event.x());
		}

		@Override
		protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
			this.setFromMouse(event.x());
		}

		@Override
		public boolean keyPressed(KeyEvent event) {
			if (event.key() == GLFW.GLFW_KEY_LEFT || event.key() == GLFW.GLFW_KEY_RIGHT) {
				this.setter.accept(Math.clamp(this.getter.getAsDouble() + (event.key() == GLFW.GLFW_KEY_LEFT ? -0.02 : 0.02), 0.0, 1.0));
				return true;
			}

			return false;
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			int y = this.getY() + this.height / 2 - 4;
			int radius = 4;
			Ui.round(graphics, this.getX(), y, radius * 2, 8, radius, this.gradient.applyAsInt(0));
			Ui.round(graphics, this.getX() + this.width - radius * 2, y, radius * 2, 8, radius, this.gradient.applyAsInt(1));

			for (int x = radius; x < this.width - radius; x += 2) {
				graphics.fill(this.getX() + x, y, this.getX() + Math.min(x + 2, this.width - radius), y + 8, this.gradient.applyAsInt((double) (x - radius) / (this.width - radius * 2)));
			}

			int knob = this.getX() + 5 + (int) Math.round(this.getter.getAsDouble() * (this.width - 10));
			Ui.round(graphics, knob - 6, y - 2, 12, 12, 6, Ui.WHITE);
			Ui.round(graphics, knob - 4, y, 8, 8, 4, this.gradient.applyAsInt(this.getter.getAsDouble()));
		}
	}

	/** Botão com um ícone do jogo. */
	public static final class IconButton extends Base {
		private final Identifier sprite;
		private final BooleanSupplier selected;
		private final Runnable action;

		public IconButton(int x, int y, int size, String label, Identifier sprite, BooleanSupplier selected, Runnable action) {
			super(x, y, size, size, label);
			this.sprite = sprite;
			this.selected = selected;
			this.action = action;
		}

		@Override
		void activate() {
			this.action.run();
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			Ui.round(graphics, this.getX(), this.getY(), this.width, this.height, 6, this.selected.getAsBoolean() ? Ui.TRACK : Ui.mix(this.hover(), Ui.PANEL, Ui.CARD_HOVER));
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.sprite, this.getX() + (this.width - 18) / 2, this.getY() + (this.height - 18) / 2, 18, 18);
		}
	}
}
