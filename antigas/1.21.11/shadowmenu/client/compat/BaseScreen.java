package shadowmenu.client.compat;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.input.MouseInput;
import net.minecraft.text.Text;

/** Ecrã com a mesma forma em todas as versões do jogo. */
public abstract class BaseScreen extends Screen {
	private int modifiers;
	private boolean doubleClick;

	protected BaseScreen(Text title) {
		super(title);
	}

	/** Fundo do ecrã; a versão de base desenha o do jogo. */
	protected void background(DrawContext graphics, int mouseX, int mouseY, float delta) {
		super.renderBackground(graphics, mouseX, mouseY, delta);
	}

	@Override
	public final void renderBackground(DrawContext graphics, int mouseX, int mouseY, float delta) {
		this.background(graphics, mouseX, mouseY, delta);
	}

	/** Desenha o conteúdo; a versão de base desenha os botões. */
	protected void draw(DrawContext graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
	}

	protected boolean clicked(double mouseX, double mouseY, int button) {
		return super.mouseClicked(this.click(mouseX, mouseY, button), this.doubleClick);
	}

	protected boolean released(double mouseX, double mouseY, int button) {
		return super.mouseReleased(this.click(mouseX, mouseY, button));
	}

	protected boolean dragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		return super.mouseDragged(this.click(mouseX, mouseY, button), deltaX, deltaY);
	}

	protected boolean key(int key, int scancode) {
		return super.keyPressed(new KeyInput(key, scancode, this.modifiers));
	}

	private Click click(double mouseX, double mouseY, int button) {
		return new Click(mouseX, mouseY, new MouseInput(button, this.modifiers));
	}

	@Override
	public final void render(DrawContext graphics, int mouseX, int mouseY, float delta) {
		this.draw(graphics, mouseX, mouseY, delta);
	}

	@Override
	public final boolean mouseClicked(Click click, boolean doubleClick) {
		this.modifiers = click.comp_4797();
		this.doubleClick = doubleClick;
		return this.clicked(click.comp_4798(), click.comp_4799(), click.button());
	}

	@Override
	public final boolean mouseReleased(Click click) {
		this.modifiers = click.comp_4797();
		return this.released(click.comp_4798(), click.comp_4799(), click.button());
	}

	@Override
	public final boolean mouseDragged(Click click, double deltaX, double deltaY) {
		this.modifiers = click.comp_4797();
		return this.dragged(click.comp_4798(), click.comp_4799(), click.button(), deltaX, deltaY);
	}

	@Override
	public final boolean keyPressed(KeyInput input) {
		this.modifiers = input.comp_4797();
		return this.key(input.comp_4795(), input.comp_4796());
	}
}
