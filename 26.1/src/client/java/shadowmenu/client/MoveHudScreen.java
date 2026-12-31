package shadowmenu.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

import shadowmenu.client.ui.Ui;

/** Arrastar cada peça com o rato; a roda muda o tamanho e o botão direito liga ou desliga. */
public final class MoveHudScreen extends Screen {
	private static final float SNAP = 3.0f;
	private static final float GAP = 2.0f;
	private final Screen parent;
	private HudModule dragging;
	private double grabX;
	private double grabY;

	public MoveHudScreen(Screen parent) {
		super(Component.translatable("shadowmenu.option.move"));
		this.parent = parent;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		if (this.minecraft.level == null) {
			super.extractBackground(graphics, mouseX, mouseY, partialTick);
		} else {
			graphics.fill(0, 0, this.width, this.height, 0x40000000);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		ShadowMenuConfig config = ShadowMenuConfig.get();
		HudModule active = this.dragging != null ? this.dragging : this.moduleAt(mouseX, mouseY);
		KeystrokesHud.updatePresses(this.minecraft, this.minecraft.options);

		for (HudModule module : HudModule.values()) {
			KeystrokesHud.extract(graphics, this.minecraft, config, module);
			int left = (int) module.left(this.width);
			int top = (int) module.top(this.height);
			int right = (int) Math.ceil(module.left(this.width) + module.width());
			int bottom = (int) Math.ceil(module.top(this.height) + module.height());

			if (!module.settings().enabled) {
				graphics.fill(left, top, right, bottom, 0xB0400000);
			}

			int color = module == active ? Ui.ACCENT : module.settings().enabled ? 0x80FFFFFF : 0xFFFF5555;
			graphics.outline(left - 1, top - 1, right - left + 2, bottom - top + 2, color);
		}

		String hint = I18n.get("shadowmenu.move.hint");
		Ui.Frame frame = Ui.frame(0, 0, 412, 234, 8);
		int width = Ui.width(Ui.Type.SMALL, hint) + 20;
		frame.push(graphics);
		Ui.round(graphics, -width / 2, 0, width, 18, 9, Ui.PANEL);
		Ui.centered(graphics, Ui.Type.SMALL, hint, 0, 5, Ui.TEXT);
		graphics.pose().popMatrix();
	}

	/** A última peça desenhada fica por cima, por isso procura-se de trás para a frente. */
	private HudModule moduleAt(double x, double y) {
		HudModule[] modules = HudModule.values();

		for (int i = modules.length - 1; i >= 0; i--) {
			if (modules[i].contains(x, y, this.width, this.height)) {
				return modules[i];
			}
		}

		return null;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		HudModule module = this.moduleAt(event.x(), event.y());

		if (module != null && event.button() == 0) {
			this.dragging = module;
			this.grabX = event.x() - module.left(this.width);
			this.grabY = event.y() - module.top(this.height);
			return true;
		}

		if (module != null && event.button() == 1) {
			module.settings().enabled = !module.settings().enabled;
			return true;
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
		if (this.dragging == null) {
			return super.mouseDragged(event, deltaX, deltaY);
		}

		float width = this.dragging.width();
		float height = this.dragging.height();
		float[] snapX = new float[3 + 4 * (HudModule.values().length - 1)];
		float[] snapY = new float[snapX.length];
		snapX[1] = this.width - width;
		snapX[2] = (this.width - width) / 2.0f;
		snapY[1] = this.height - height;
		snapY[2] = (this.height - height) / 2.0f;
		int i = 3;

		for (HudModule other : HudModule.values()) {
			if (other != this.dragging) {
				i = addEdges(snapX, snapY, i, other, width, height);
			}
		}

		this.dragging.moveTo(snap((float) (event.x() - this.grabX), snapX), snap((float) (event.y() - this.grabY), snapY), this.width, this.height);
		return true;
	}

	/** Encostar às outras peças: alinhado com elas, ou logo ao lado. */
	private int addEdges(float[] snapX, float[] snapY, int i, HudModule other, float width, float height) {
		float left = other.left(this.width);
		float top = other.top(this.height);
		float right = left + other.width();
		float bottom = top + other.height();
		snapX[i] = left;
		snapY[i++] = top;
		snapX[i] = right - width;
		snapY[i++] = bottom - height;
		snapX[i] = right + GAP;
		snapY[i++] = bottom + GAP;
		snapX[i] = left - GAP - width;
		snapY[i++] = top - GAP - height;
		return i;
	}

	private static float snap(float value, float[] targets) {
		float best = value;
		float distance = SNAP;

		for (float target : targets) {
			if (Math.abs(target - value) < distance) {
				distance = Math.abs(target - value);
				best = target;
			}
		}

		return best;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		this.dragging = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		HudModule module = this.dragging != null ? this.dragging : this.moduleAt(mouseX, mouseY);

		if (module == null) {
			return false;
		}

		HudModule.Settings settings = module.settings();
		settings.scale = Math.clamp(settings.scale + (float) Math.signum(scrollY) * 0.05f, HudModule.MIN_SCALE, HudModule.MAX_SCALE);
		return true;
	}

	@Override
	public void removed() {
		ShadowMenuConfig.get().save();
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(this.parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
