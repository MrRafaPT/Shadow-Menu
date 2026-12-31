package shadowmenu.base;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Carrega as classes de {@code shadowmenu.client} de uma versão; tudo o resto vem do jogo. */
final class LiveLoader extends ClassLoader {
	private static final String PREFIX = "shadowmenu.client.";
	/** null: a versão que veio com o mod. */
	private final Path jar;

	LiveLoader(Path jar) {
		super("shadowmenu-live", LiveLoader.class.getClassLoader());
		this.jar = jar;
	}

	private byte[] read(String name) throws IOException {
		if (this.jar == null) {
			try (InputStream stream = LiveLoader.class.getResourceAsStream("/" + name)) {
				return stream == null ? null : stream.readAllBytes();
			}
		}

		try (ZipFile zip = new ZipFile(this.jar.toFile())) {
			ZipEntry entry = zip.getEntry(name);
			return entry == null ? null : zip.getInputStream(entry).readAllBytes();
		}
	}

	@Override
	protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
		if (!name.startsWith(PREFIX)) {
			return super.loadClass(name, resolve);
		}

		synchronized (this.getClassLoadingLock(name)) {
			Class<?> found = this.findLoadedClass(name);

			if (found == null) {
				try {
					byte[] bytes = this.read("live/" + name.replace('.', '/') + ".class");

					if (bytes == null) {
						throw new ClassNotFoundException(name);
					}

					found = this.defineClass(name, bytes, 0, bytes.length);
				} catch (IOException e) {
					throw new ClassNotFoundException(name, e);
				}
			}

			if (resolve) {
				this.resolveClass(found);
			}

			return found;
		}
	}

	/** O vídeo e o fundo do menu inicial também vêm da versão trocada. */
	@Override
	public InputStream getResourceAsStream(String name) {
		if (this.jar != null) {
			try {
				byte[] bytes = this.read(name);

				if (bytes != null) {
					return new ByteArrayInputStream(bytes);
				}
			} catch (IOException e) {
				Live.LOGGER.warn("Could not read {}", name, e);
			}
		}

		return super.getResourceAsStream(name);
	}
}
