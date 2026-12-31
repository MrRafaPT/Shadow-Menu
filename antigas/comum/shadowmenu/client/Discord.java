package shadowmenu.client;

import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

import net.fabricmc.loader.api.FabricLoader;

import shadowmenu.base.Live;

/**
 * Mostra o Shadow Menu no perfil do Discord, com um botão para baixar. Fala só com o Discord aberto
 * neste computador. Nunca envia o nome do jogador nem o do servidor.
 */
final class Discord {
	/** Aplicação criada em discord.com/developers; o nome dela é o que aparece no perfil. */
	private static final String APPLICATION = "1588210705029406720";
	private static final String DOWNLOAD = "https://github.com/MrRafaPT/Shadow-Menu/releases/latest";
	private static final int HANDSHAKE = 0;
	private static final int FRAME = 1;
	private static final int CLOSE = 2;
	private static final int PING = 3;
	private static final int PONG = 4;
	/** O Discord aceita uma mudança a cada 15 segundos. */
	private static final long INTERVAL = 15_000L;
	private static final long RETRY = 30_000L;
	private static final long STARTED = System.currentTimeMillis();
	/** O que mostrar agora; null não mostra nada. */
	private static volatile String wanted;
	private static volatile String details = "";
	private static volatile String button = "";
	private static volatile boolean running;
	private static Thread thread;

	private Discord() {
	}

	private static String application() {
		String own = ShadowMenuConfig.get().discordApplication;
		return own != null && own.matches("\\d{15,22}") ? own : APPLICATION;
	}

	static void tick(MinecraftClient client) {
		ShadowMenuConfig config = ShadowMenuConfig.get();

		// Ao arrancar, os textos só existem depois do ecrã de carregamento.
		if (application().isEmpty() || client.getOverlay() != null && thread == null) {
			return;
		}

		if (!config.enabled || !config.discord) {
			wanted = null;
			return;
		}

		String place = client.world == null ? "menu" : client.getServer() != null ? "world" : "server";
		details = "Minecraft " + FabricLoader.getInstance().getModContainer("minecraft").map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("");
		button = I18n.translate("shadowmenu.discord.download");
		wanted = I18n.translate("shadowmenu.discord." + place);

		if (thread == null) {
			running = true;
			thread = new Thread(Discord::run, "Shadow Menu Discord");
			thread.setDaemon(true);
			thread.start();
		}
	}

	/** Antes de trocar de versão: a nova abre a sua própria ligação. */
	static void stop() {
		running = false;

		if (thread != null) {
			thread.interrupt();
			thread = null;
		}
	}

	private static void run() {
		while (running) {
			try (Pipe pipe = connect()) {
				if (pipe != null) {
					serve(pipe);
				}
			} catch (IOException e) {
				Live.LOGGER.debug("Discord went away", e);
			} catch (InterruptedException e) {
				return;
			} catch (RuntimeException e) {
				Live.LOGGER.warn("Discord presence stopped", e);
				return;
			}

			// Sem o Discord aberto, volta a ver de vez em quando.
			if (!pause(RETRY)) {
				return;
			}
		}
	}

	private static boolean pause(long time) {
		try {
			Thread.sleep(time);
			return running;
		} catch (InterruptedException e) {
			return false;
		}
	}

	private static void serve(Pipe pipe) throws IOException, InterruptedException {
		JsonObject hello = new JsonObject();
		hello.addProperty("v", 1);
		hello.addProperty("client_id", application());
		pipe.send(HANDSHAKE, hello);
		pipe.answer();
		String shown = null;

		while (running) {
			String now = wanted;

			if (now == null ? shown != null : !now.equals(shown)) {
				pipe.send(FRAME, activity(now));
				pipe.answer();
				shown = now;
				Thread.sleep(INTERVAL);
			} else {
				Thread.sleep(1000L);
			}
		}
	}

	private static JsonObject activity(String state) {
		JsonObject args = new JsonObject();
		args.addProperty("pid", ProcessHandle.current().pid());

		if (state != null) {
			JsonObject activity = new JsonObject();
			activity.addProperty("details", details);
			activity.addProperty("state", state);
			JsonObject times = new JsonObject();
			times.addProperty("start", STARTED);
			activity.add("timestamps", times);
			JsonObject download = new JsonObject();
			download.addProperty("label", button);
			download.addProperty("url", DOWNLOAD);
			JsonArray buttons = new JsonArray();
			buttons.add(download);
			activity.add("buttons", buttons);
			args.add("activity", activity);
		}

		JsonObject command = new JsonObject();
		command.addProperty("cmd", "SET_ACTIVITY");
		command.add("args", args);
		command.addProperty("nonce", UUID.randomUUID().toString());
		return command;
	}

	/** O Discord usa um de dez canais, conforme quantos estão abertos. */
	private static Pipe connect() {
		boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");

		for (int i = 0; i < 10; i++) {
			try {
				if (windows) {
					return new WindowsPipe("\\\\.\\pipe\\discord-ipc-" + i);
				}

				String folder = System.getenv("XDG_RUNTIME_DIR");
				folder = folder == null ? System.getenv("TMPDIR") : folder;
				Path path = Path.of(folder == null ? "/tmp" : folder, "discord-ipc-" + i);

				if (Files.exists(path)) {
					return new UnixPipe(path);
				}
			} catch (IOException e) {
				Live.LOGGER.debug("No Discord on channel {}", i);
			}
		}

		return null;
	}

	/** Cada mensagem: tipo e tamanho em 4 bytes cada, e o texto JSON. */
	private abstract static class Pipe implements Closeable {
		abstract void write(byte[] bytes) throws IOException;

		abstract void read(byte[] bytes) throws IOException;

		void send(int type, JsonObject json) throws IOException {
			byte[] text = json.toString().getBytes(StandardCharsets.UTF_8);
			this.write(ByteBuffer.allocate(8 + text.length).order(ByteOrder.LITTLE_ENDIAN).putInt(type).putInt(text.length).put(text).array());
		}

		/** Lê a resposta ao que se acabou de enviar. Escrever enquanto se espera bloquearia no Windows. */
		void answer() throws IOException {
			while (true) {
				byte[] head = new byte[8];
				this.read(head);
				ByteBuffer header = ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN);
				int type = header.getInt();
				int length = header.getInt();

				if (length < 0 || length > 1 << 20) {
					throw new IOException("Unexpected size " + length);
				}

				byte[] text = new byte[length];
				this.read(text);
				JsonObject json = JsonParser.parseString(new String(text, StandardCharsets.UTF_8)).getAsJsonObject();

				if (type == PING) {
					this.send(PONG, json);
				} else if (type == CLOSE) {
					Live.LOGGER.warn("Discord refused the presence: {}", json);
					throw new EOFException("closed");
				} else {
					if (json.has("evt") && !json.get("evt").isJsonNull() && json.get("evt").getAsString().equals("ERROR")) {
						Live.LOGGER.warn("Discord did not accept the presence: {}", json.get("data"));
					}

					return;
				}
			}
		}
	}

	private static final class WindowsPipe extends Pipe {
		private final RandomAccessFile file;

		WindowsPipe(String name) throws IOException {
			this.file = new RandomAccessFile(name, "rw");
		}

		@Override
		void write(byte[] bytes) throws IOException {
			this.file.write(bytes);
		}

		@Override
		void read(byte[] bytes) throws IOException {
			this.file.readFully(bytes);
		}

		@Override
		public void close() throws IOException {
			this.file.close();
		}
	}

	private static final class UnixPipe extends Pipe {
		private final SocketChannel channel = SocketChannel.open(StandardProtocolFamily.UNIX);

		UnixPipe(Path path) throws IOException {
			this.channel.connect(UnixDomainSocketAddress.of(path));
		}

		@Override
		void write(byte[] bytes) throws IOException {
			ByteBuffer buffer = ByteBuffer.wrap(bytes);

			while (buffer.hasRemaining()) {
				this.channel.write(buffer);
			}
		}

		@Override
		void read(byte[] bytes) throws IOException {
			ByteBuffer buffer = ByteBuffer.wrap(bytes);

			while (buffer.hasRemaining()) {
				if (this.channel.read(buffer) < 0) {
					throw new EOFException();
				}
			}
		}

		@Override
		public void close() throws IOException {
			this.channel.close();
		}
	}
}
