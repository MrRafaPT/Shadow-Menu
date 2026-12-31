package shadowmenu.client;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import com.mojang.blaze3d.platform.NativeImage;

import shadowmenu.base.Live;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Vídeo de entrada: toca uma vez ao abrir o jogo, antes do menu principal. Qualquer tecla ou clique salta. */
public final class IntroScreen extends Screen {
	private static final int FRAMES = 165;
	private static final double FPS = 30.0;
	private static final int WIDTH = 1600;
	private static final int HEIGHT = 900;
	private static final Identifier TEXTURE = ShadowMenuClient.id("intro_frame");

	private record Frame(int index, NativeImage image) {
	}

	private final Screen next;
	/** Imagens já descodificadas, prontas a mostrar. */
	private final BlockingQueue<Frame> ready = new ArrayBlockingQueue<>(8);
	private volatile boolean closed;
	private volatile boolean failed;
	private DynamicTexture texture;
	private SoundInstance sound;
	private long start;

	private IntroScreen(Screen next) {
		super(Component.literal("Shadow Menu"));
		this.next = next;
		Thread decoder = new Thread(this::decode, "Shadow Menu intro");
		decoder.setDaemon(true);
		decoder.start();
	}

	/** Chamado sempre que o jogo muda de ecrã; troca só o primeiro menu principal. */
	static Screen before(Screen screen) {
		if (Live.introPlayed) {
			return screen;
		}

		Live.introPlayed = true;
		return ShadowMenuConfig.get().intro ? new IntroScreen(screen) : screen;
	}

	private void decode() {
		try {
			for (int i = 0; i < FRAMES && !this.closed; i++) {
				Frame frame = new Frame(i, Picture.read(String.format(java.util.Locale.ROOT, "intro/%03d.jpg", i + 1), WIDTH, HEIGHT));

				while (!this.closed && !this.ready.offer(frame, 100, TimeUnit.MILLISECONDS)) {
					// Espera que o ecrã gaste as imagens que já estão prontas.
				}

				if (this.closed) {
					frame.image.close();
				}
			}
		} catch (Exception e) {
			ShadowMenuClient.LOGGER.warn("Could not play the intro", e);
			this.failed = true;
		}

		if (this.closed) {
			this.discardReady();
		}
	}

	private void discardReady() {
		Frame frame;

		while ((frame = this.ready.poll()) != null) {
			frame.image.close();
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		graphics.fill(0, 0, this.width, this.height, 0xFF000000);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		// Só começa quando o ecrã de carregamento desaparece.
		if (this.minecraft.getOverlay() != null) {
			return;
		}

		if (this.start == 0) {
			this.start = System.nanoTime();
			this.sound = SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(ShadowMenuClient.id("intro")), 1.0f, 1.0f);
			this.minecraft.getSoundManager().play(this.sound);
		}

		int wanted = (int) ((System.nanoTime() - this.start) / 1.0e9 * FPS);
		this.showFrame(wanted);

		if (this.texture != null) {
			// Preenche o ecrã todo, cortando as margens se a proporção for outra.
			Picture.cover(graphics, TEXTURE, WIDTH, HEIGHT, this.width, this.height);
		}
	}

	/** Mostra a imagem certa para este momento, saltando as que ficaram para trás. */
	private void showFrame(int wanted) {
		Frame latest = null;

		while (this.ready.peek() != null && this.ready.peek().index <= wanted) {
			if (latest != null) {
				latest.image.close();
			}

			latest = this.ready.poll();
		}

		if (latest == null) {
			return;
		}

		if (this.texture == null) {
			this.texture = Picture.texture(latest.image);
			this.minecraft.getTextureManager().register(TEXTURE, this.texture);
		} else {
			this.texture.setPixels(latest.image);
			this.texture.upload();
		}
	}

	@Override
	public void tick() {
		if (this.failed || this.start != 0 && System.nanoTime() - this.start > FRAMES / FPS * 1.0e9) {
			this.onClose();
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		this.onClose();
		return true;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		this.onClose();
		return true;
	}

	@Override
	public void onClose() {
		if (this.minecraft.getOverlay() == null) {
			this.minecraft.setScreen(this.next);
		}
	}

	@Override
	public void removed() {
		this.closed = true;
		this.discardReady();

		if (this.sound != null) {
			this.minecraft.getSoundManager().stop(this.sound);
		}

		if (this.texture != null) {
			// Só depois de este fotograma acabar de ser desenhado.
			this.texture = null;
			Minecraft.getInstance().schedule(() -> Minecraft.getInstance().getTextureManager().release(TEXTURE));
		}
	}
}
