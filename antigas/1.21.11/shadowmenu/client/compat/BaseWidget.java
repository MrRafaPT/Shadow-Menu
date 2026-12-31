package shadowmenu.client.compat;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.input.KeyInput;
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
	public final void onClick(Click click, boolean doubleClick) {
		this.press(click.comp_4798());
	}

	@Override
	protected final void onDrag(Click click, double deltaX, double deltaY) {
		this.drag(click.comp_4798());
	}

	@Override
	public final boolean keyPressed(KeyInput input) {
		return this.key(input.comp_4795());
	}
}
