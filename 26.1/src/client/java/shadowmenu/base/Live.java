package shadowmenu.base;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.PackSource;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Troca o menu, o HUD e as funções com o jogo aberto. Basta pôr o .jar mais recente na pasta
 * {@code shadow-menu-atualizar}; a versão mais nova entre essa pasta e a pasta mods é a que se usa.
 * Os mixins e os eventos não se podem trocar: uma versão que precise de outros tem um {@link #API} maior.
 */
public final class Live {
	/** Sobe quando a parte fixa muda de forma a que uma versão nova não funcione por cima desta. */
	public static final int API = 1;
	public static final Logger LOGGER = LoggerFactory.getLogger("Shadow Menu");
	public static final Path FOLDER = FabricLoader.getInstance().getGameDir().resolve("shadow-menu-atualizar");
	private static final Path CACHE = FabricLoader.getInstance().getConfigDir().resolve("shadowmenu-cache");
	private static final String INFO = "live/info.txt";
	private static final int CHECK_TICKS = 20;
	static final Map<String, KeyMapping> KEYS = new HashMap<>();
	private static final SystemToast.SystemToastId TOAST = new SystemToast.SystemToastId(8000L);

	/** Versão, compatibilidade, impressão digital das texturas e versão do jogo, escritas ao compilar. */
	private record Info(String version, int api, String assets, String game) {
		static Info read(InputStream stream) throws IOException {
			if (stream == null) {
				return null;
			}

			String[] lines = new String(stream.readAllBytes(), StandardCharsets.UTF_8).strip().split("\\s+");
			return new Info(lines[0], Integer.parseInt(lines[1]), lines[2], lines.length > 3 ? lines[3] : "");
		}

		/** 1.21.4 não serve na 1.21.11, mas 26.1 serve na 26.1.2. */
		boolean fits() {
			String running = FabricLoader.getInstance().getModContainer("minecraft").map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("");
			return this.game.isEmpty() || running.equals(this.game) || running.startsWith(this.game + ".") || running.startsWith(this.game + "-");
		}
	}

	/** {@code jar} é null na versão que veio com o mod. */
	private record Version(Info info, Path jar) {
	}

	private static Hooks hooks = new Hooks();
	private static Version active;
	private static Version waiting;
	private static CompletableFuture<Version> search;
	private static String lastSeen = "";
	private static String rejected = "";
	private static int ticks;
	/** Fica aqui para o vídeo não voltar a tocar depois de uma troca. */
	public static boolean introPlayed;

	private Live() {
	}

	public static Hooks hooks() {
		return hooks;
	}

	public static String version() {
		return active == null ? "" : active.info.version;
	}

	/** Uma tecla registada ao arrancar; as que uma versão nova trouxer funcionam, mas só ficam nos Controles depois de reiniciar. */
	public static KeyMapping key(String name, int key, KeyMapping.Category category) {
		return KEYS.computeIfAbsent(name, id -> new KeyMapping(id, key, category));
	}

	static void start() {
		try {
			Files.createDirectories(FOLDER);
			clearCache();
			Version bundled = new Version(Info.read(Live.class.getResourceAsStream("/" + INFO)), null);
			active = bundled;
			Version newer = find(folderState());

			if (newer != null && newer.info.api <= API) {
				try {
					hooks = load(newer);
					active = newer;
					return;
				} catch (Throwable e) {
					LOGGER.error("Could not start version {}, using the bundled one", newer.info.version, e);
				}
			}

			hooks = load(bundled);
		} catch (Exception e) {
			throw new IllegalStateException("Shadow Menu could not start", e);
		}
	}

	private static Hooks load(Version version) throws Exception {
		return (Hooks) new LiveLoader(version.jar).loadClass("shadowmenu.client.Core").getConstructor().newInstance();
	}

	static void tick(Minecraft client) {
		if (search != null) {
			if (search.isDone()) {
				Version found = search.join();
				search = null;

				if (found != null) {
					waiting = found;
				}
			}
		} else if (++ticks % CHECK_TICKS == 0) {
			String state = folderState();

			// Só depois de a pasta ficar igual um segundo, para não apanhar uma cópia a meio.
			if (!state.isEmpty() && state.equals(lastSeen) && !state.equals(rejected)) {
				rejected = state;
				search = CompletableFuture.supplyAsync(() -> find(state));
			}

			lastSeen = state;
		}

		// Recarregar a meio de um combate parava o jogo: espera por um menu, pausa ou ecrã inicial.
		if (waiting != null && client.getOverlay() == null && (client.screen != null || client.level == null)) {
			Version next = waiting;
			waiting = null;
			apply(client, next);
		}
	}

	private static void apply(Minecraft client, Version next) {
		if (next.info.api > API) {
			toast(client, "shadowmenu.live.restart", next.info.version);
			return;
		}

		Hooks loaded;

		try {
			hooks.save();
			loaded = load(next);
		} catch (Throwable e) {
			LOGGER.error("Could not load version {}", next.info.version, e);
			toast(client, "shadowmenu.live.failed", next.info.version);
			return;
		}

		boolean ownScreen = hooks.owns(client.screen);
		hooks.close(client);
		Version old = active;
		hooks = loaded;
		active = next;

		if (ownScreen) {
			client.setScreen(null);
		}

		hooks.open(client);
		LOGGER.info("Updated from {} to {} without restarting", old.info.version, next.info.version);

		if (old.info.assets.equals(next.info.assets)) {
			toast(client, "shadowmenu.live.done", next.info.version);
		} else {
			client.reloadResourcePacks().thenRunAsync(() -> toast(client, "shadowmenu.live.done", next.info.version), client);
		}
	}

	private static void toast(Minecraft client, String key, String version) {
		SystemToast.forceHide(client.getToastManager(), TOAST);
		client.getToastManager().addToast(SystemToast.multiline(client, TOAST, Component.literal("Shadow Menu " + version), Component.translatable(key)));
	}

	private static String folderState() {
		StringBuilder state = new StringBuilder();

		try (DirectoryStream<Path> files = Files.newDirectoryStream(FOLDER, "*.jar")) {
			for (Path file : files) {
				state.append(file.getFileName()).append(Files.size(file)).append(Files.getLastModifiedTime(file).toMillis()).append(';');
			}
		} catch (IOException e) {
			return "";
		}

		return state.toString();
	}

	/** A versão mais nova da pasta, já copiada para o ficheiro original ficar livre; null se não houver nenhuma mais nova. */
	private static Version find(String state) {
		Version best = null;
		Path source = null;

		if (state.isEmpty()) {
			return null;
		}

		try (DirectoryStream<Path> files = Files.newDirectoryStream(FOLDER, "*.jar")) {
			for (Path file : files) {
				Info info;

				try (ZipFile zip = new ZipFile(file.toFile())) {
					ZipEntry mod = zip.getEntry("fabric.mod.json");
					ZipEntry entry = zip.getEntry(INFO);
					info = mod == null || entry == null ? null : Info.read(zip.getInputStream(entry));
				} catch (IOException | RuntimeException e) {
					LOGGER.warn("Could not read {}", file, e);
					continue;
				}

				if (info != null && info.fits() && compare(info.version, (best == null ? active : best).info.version) > 0) {
					best = new Version(info, null);
					source = file;
				}
			}

			if (best == null) {
				return null;
			}

			Files.createDirectories(CACHE);
			Path copy = CACHE.resolve(best.info.version + "-" + System.nanoTime() + ".jar");
			Files.copy(source, copy, StandardCopyOption.REPLACE_EXISTING);
			return new Version(best.info, copy);
		} catch (IOException e) {
			LOGGER.warn("Could not prepare the update", e);
			return null;
		}
	}

	static int compare(String first, String second) {
		String[] a = first.split("[.+-]");
		String[] b = second.split("[.+-]");

		for (int i = 0; i < Math.max(a.length, b.length); i++) {
			int difference = Integer.compare(number(a, i), number(b, i));

			if (difference != 0) {
				return difference;
			}
		}

		return 0;
	}

	private static int number(String[] parts, int index) {
		return index < parts.length && parts[index].matches("\\d{1,8}") ? Integer.parseInt(parts[index]) : 0;
	}

	private static void clearCache() throws IOException {
		if (!Files.isDirectory(CACHE)) {
			return;
		}

		try (DirectoryStream<Path> files = Files.newDirectoryStream(CACHE, "*.jar")) {
			for (Path file : files) {
				try {
					Files.deleteIfExists(file);
				} catch (IOException e) {
					LOGGER.debug("Still in use: {}", file);
				}
			}
		}
	}

	/** As texturas, letras e textos da versão trocada, por cima dos que vieram com o mod. */
	public static PackResources resources() {
		if (active == null || active.jar == null) {
			return null;
		}

		PackLocationInfo info = new PackLocationInfo("shadowmenu_live", Component.literal("Shadow Menu"), PackSource.BUILT_IN, Optional.empty());
		return new FilePackResources.FileResourcesSupplier(active.jar).openPrimary(info);
	}
}
