package shadowmenu.client;

import java.lang.reflect.Method;

import com.mojang.realmsclient.RealmsMainScreen;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import net.fabricmc.loader.api.FabricLoader;

import shadowmenu.client.ui.Ui;
import shadowmenu.client.ui.Widgets;

/** Menu inicial com o visual do mod, no lugar do menu do jogo. */
public final class HomeScreen extends Screen {
	private static final int HEIGHT = 230;
	private static final int LEFT = 26;
	private static final int BUTTON_WIDTH = 158;
	private static final int HALF = (BUTTON_WIDTH - 4) / 2;
	private static final int ART_WIDTH = 1920;
	private static final int ART_HEIGHT = 1080;
	private static final int SPARKS = 34;
	private static final Identifier ART = ShadowMenuClient.id("home_art");
	private static boolean artReady;
	private static boolean artFailed;
	private Ui.Frame frame = new Ui.Frame(0, 0, 1);

	public HomeScreen() {
		super(Component.translatable("shadowmenu.title"));
	}

	/** Troca o menu do jogo por este, e na primeira vez passa antes pelo vídeo de entrada. */
	public static Screen replace(Screen screen) {
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled) {
			return screen;
		}

		// Ao sair de um mundo o jogo pede "nenhum ecrã" e só depois cria o menu.
		boolean title = screen instanceof TitleScreen || screen == null && config.homeMenu && Minecraft.getInstance().level == null;
		return title ? IntroScreen.before(config.homeMenu ? new HomeScreen() : screen) : screen;
	}

	@Override
	protected void init() {
		this.updateFrame();
		int y = 72;
		Widgets.MenuButton last = LastServer.exists()
				? new Widgets.MenuButton(LEFT, y, BUTTON_WIDTH, 32, LastServer.label(), I18n.get("shadowmenu.home.last"), true, () -> LastServer.connect(this.minecraft, this))
				: new Widgets.MenuButton(LEFT, y, BUTTON_WIDTH, 32, I18n.get("shadowmenu.home.last"), I18n.get("shadowmenu.home.last.none"), false, null);
		this.addRenderableWidget(last);
		y += 38;
		this.button(LEFT, y, BUTTON_WIDTH, "singleplayer", () -> this.minecraft.setScreen(new SelectWorldScreen(this)));
		y += 24;
		this.button(LEFT, y, HALF, "multiplayer", () -> this.minecraft.setScreen(this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this)));
		this.button(LEFT + HALF + 4, y, HALF, "realms", () -> this.minecraft.setScreen(new RealmsMainScreen(this)));
		y += 24;
		boolean mods = FabricLoader.getInstance().isModLoaded("modmenu");
		this.button(LEFT, y, mods ? HALF : BUTTON_WIDTH, "shadow", () -> this.minecraft.setScreen(new ShadowMenuScreen(this)));

		if (mods) {
			this.button(LEFT + HALF + 4, y, HALF, "mods", this::openMods);
		}

		y += 24;
		this.button(LEFT, y, HALF, "options", () -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options, false)));
		this.button(LEFT + HALF + 4, y, HALF, "quit", this.minecraft::stop);
	}

	private void button(int x, int y, int width, String key, Runnable action) {
		this.addRenderableWidget(new Widgets.MenuButton(x, y, width, 20, I18n.get("shadowmenu.home." + key), null, false, action));
	}

	/** O ecrã do Mod Menu, sem obrigar a tê-lo instalado. */
	private void openMods() {
		try {
			for (Method method : Class.forName("com.terraformersmc.modmenu.api.ModMenuApi").getMethods()) {
				if (method.getName().equals("createModsScreen") && method.getParameterCount() == 1) {
					this.minecraft.setScreen((Screen) method.invoke(null, this));
					return;
				}
			}
		} catch (ReflectiveOperationException | LinkageError e) {
			ShadowMenuClient.LOGGER.warn("Could not open Mod Menu", e);
		}
	}

	/** Encostado à esquerda, com a altura centrada. */
	private void updateFrame() {
		Ui.Frame centered = Ui.frame(LEFT * 2 + BUTTON_WIDTH, HEIGHT, 384, HEIGHT + 6, -1);
		this.frame = new Ui.Frame(0, centered.y(), centered.scale());
	}

	/** O fundo, também usado pelo Shadow Menu quando se abre daqui. */
	static void paint(Minecraft client, GuiGraphicsExtractor graphics, int width, int height) {
		if (!artReady && !artFailed) {
			try {
				client.getTextureManager().register(ART, Picture.texture(Picture.read("home.jpg", ART_WIDTH, ART_HEIGHT)));
				artReady = true;
			} catch (Exception e) {
				ShadowMenuClient.LOGGER.warn("Could not load the start screen art", e);
				artFailed = true;
			}
		}

		graphics.fill(0, 0, width, height, 0xFF07050D);

		if (artReady) {
			Picture.cover(graphics, ART, ART_WIDTH, ART_HEIGHT, width, height);
		}

		sparks(graphics, width, height);
	}

	/** Faíscas a subir devagar, sempre no mesmo ciclo. */
	private static void sparks(GuiGraphicsExtractor graphics, int width, int height) {
		double time = System.nanoTime() / 1.0e9;

		for (int i = 0; i < SPARKS; i++) {
			double seed = i * 0.6180339887 % 1.0;
			double life = (time * (0.03 + seed * 0.05) + i * 0.377) % 1.0;
			double x = 0.36 + 0.62 * (i * 0.7548776662 % 1.0) + Math.sin(time * 0.6 + i) * 0.008;
			int alpha = (int) (Math.sin(life * Math.PI) * (70 + seed * 110));
			int size = i % 4 == 0 ? 2 : 1;
			int left = (int) (x * width);
			int top = (int) ((0.95 - life * 0.8) * height);

			if (alpha > 4) {
				graphics.fill(left, top, left + size, top + size, alpha << 24 | 0xC9A8FF);
			}
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		paint(this.minecraft, graphics, this.width, this.height);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		this.updateFrame();
		this.frame.push(graphics);
		Ui.big(graphics, "Shadow Menu", LEFT, 24, Ui.TEXT);
		Ui.text(graphics, Ui.Type.SMALL, "Minecraft " + SharedConstants.getCurrentVersion().name(), LEFT + 1, 51, Ui.MUTED);
		super.extractRenderState(graphics, (int) Math.floor(this.frame.localX(mouseX)), (int) Math.floor(this.frame.localY(mouseY)), partialTick);
		int right = (int) (this.width / this.frame.scale());
		int bottom = (int) ((this.height - this.frame.y()) / this.frame.scale());
		Ui.right(graphics, Ui.Type.SMALL, I18n.get("title.credits"), right - 8, bottom - 13, 0xFFCFC8DE);
		graphics.pose().popMatrix();
	}

	private MouseButtonEvent local(MouseButtonEvent event) {
		return new MouseButtonEvent(this.frame.localX(event.x()), this.frame.localY(event.y()), event.buttonInfo());
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return super.mouseClicked(this.local(event), doubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		return super.mouseReleased(this.local(event));
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
