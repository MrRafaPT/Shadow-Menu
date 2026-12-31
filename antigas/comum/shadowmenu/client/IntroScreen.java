package shadowmenu.client;

import shadowmenu.client.compat.Compat;
import shadowmenu.client.compat.BaseScreen;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import net.minecraft.client.texture.NativeImage;

import shadowmenu.base.Live;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundEvent;

/** Vídeo de entrada: toca uma vez ao abrir o jogo, antes do menu principal. Qualquer tecla ou clique salta. */
public final class IntroScreen extends BaseScreen {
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
	private NativeImageBackedTexture texture;
	private SoundInstance sound;
	private long start;

	private IntroScreen(Screen next) {
		super(Text.literal("Shadow Menu"));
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
	protected void background(DrawContext graphics, int mouseX, int mouseY, float delta) {
		graphics.fill(0, 0, this.width, this.height, 0xFF000000);
	}

	@Override
	protected void draw(DrawContext graphics, int mouseX, int mouseY, float delta) {
		// Só começa quando o ecrã de carregamento desaparece.
		if (this.client.getOverlay() != null) {
			return;
		}

		if (this.start == 0) {
			this.start = System.nanoTime();
			this.sound = Compat.uiSound(SoundEvent.of(ShadowMenuClient.id("intro")));
			this.client.getSoundManager().play(this.sound);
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
			this.client.getTextureManager().registerTexture(TEXTURE, this.texture);
		} else {
			this.texture.setImage(latest.image);
			this.texture.upload();
		}
	}

	@Override
	public void tick() {
		if (this.failed || this.start != 0 && System.nanoTime() - this.start > FRAMES / FPS * 1.0e9) {
			this.close();
		}
	}

	@Override
	protected boolean key(int key, int scancode) {
		this.close();
		return true;
	}

	@Override
	protected boolean clicked(double mouseX, double mouseY, int button) {
		this.close();
		return true;
	}

	@Override
	public void close() {
		if (this.client.getOverlay() == null) {
			this.client.setScreen(this.next);
		}
	}

	@Override
	public void removed() {
		this.closed = true;
		this.discardReady();

		if (this.sound != null) {
			this.client.getSoundManager().stop(this.sound);
		}

		if (this.texture != null) {
			// Só depois de este fotograma acabar de ser desenhado.
			this.texture = null;
			MinecraftClient.getInstance().send(() -> MinecraftClient.getInstance().getTextureManager().destroyTexture(TEXTURE));
		}
	}
}
