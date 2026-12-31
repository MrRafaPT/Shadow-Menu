package shadowmenu.client.compat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Ecrã com a mesma forma em todas as versões do jogo. */
public abstract class BaseScreen extends Screen {
	private boolean backgroundDone;
	private int modifiers;

	protected BaseScreen(Text title) {
		super(title);
	}

	/** Fundo do ecrã; a versão de base desenha o do jogo. */
	protected void background(DrawContext graphics, int mouseX, int mouseY, float delta) {
		super.renderBackground(graphics, mouseX, mouseY, delta);
	}

	/** Desenha o conteúdo; a versão de base desenha os botões. */
	protected void draw(DrawContext graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
	}

	protected boolean clicked(double mouseX, double mouseY, int button) {
		return super.mouseClicked(mouseX, mouseY, button);
	}

	protected boolean released(double mouseX, double mouseY, int button) {
		return super.mouseReleased(mouseX, mouseY, button);
	}

	protected boolean dragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
	}

	protected boolean key(int key, int scancode) {
		return super.keyPressed(key, scancode, this.modifiers);
	}

	/** Nesta versão o jogo pinta o fundo junto com os botões, o que taparia o que já foi desenhado. */
	@Override
	public final void renderBackground(DrawContext graphics, int mouseX, int mouseY, float delta) {
		if (!this.backgroundDone) {
			this.background(graphics, mouseX, mouseY, delta);
		}
	}

	@Override
	public final void render(DrawContext graphics, int mouseX, int mouseY, float delta) {
		this.background(graphics, mouseX, mouseY, delta);
		this.backgroundDone = true;
		this.draw(graphics, mouseX, mouseY, delta);
		this.backgroundDone = false;
	}

	@Override
	public final boolean mouseClicked(double mouseX, double mouseY, int button) {
		return this.clicked(mouseX, mouseY, button);
	}

	@Override
	public final boolean mouseReleased(double mouseX, double mouseY, int button) {
		return this.released(mouseX, mouseY, button);
	}

	@Override
	public final boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		return this.dragged(mouseX, mouseY, button, deltaX, deltaY);
	}

	@Override
	public final boolean keyPressed(int key, int scancode, int modifiers) {
		this.modifiers = modifiers;
		return this.key(key, scancode);
	}
}
