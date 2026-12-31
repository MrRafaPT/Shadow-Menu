package shadowmenu.client.compat;

import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

/** Botão com a mesma forma em todas as versões do jogo. */
public abstract class BaseWidget extends ClickableWidget {
	protected BaseWidget(int x, int y, int width, int height, Text label) {
		super(x, y, width, height, label);
	}

	protected abstract void press(double mouseX);

	protected void drag(double mouseX) {
	}

	protected abstract boolean key(int key);

	@Override
	public final void onClick(double mouseX, double mouseY) {
		this.press(mouseX);
	}

	@Override
	protected final void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) {
		this.drag(mouseX);
	}

	@Override
	public final boolean keyPressed(int key, int scancode, int modifiers) {
		return this.key(key);
	}
}
