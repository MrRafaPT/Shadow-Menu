package shadowmenu.client;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryUtil;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/** Imagens JPEG do mod: o vídeo de entrada e o fundo do menu inicial. */
final class Picture {
	private Picture() {
	}

	static NativeImage read(String name, int expectedWidth, int expectedHeight) throws IOException {
		String path = "/assets/shadowmenu/" + name;

		try (InputStream stream = Picture.class.getResourceAsStream(path)) {
			if (stream == null) {
				throw new FileNotFoundException(path);
			}

			byte[] bytes = stream.readAllBytes();
			ByteBuffer buffer = MemoryUtil.memAlloc(bytes.length);

			try {
				buffer.put(bytes).flip();
				int[] width = new int[1];
				int[] height = new int[1];
				ByteBuffer pixels = STBImage.stbi_load_from_memory(buffer, width, height, new int[1], 4);

				if (pixels == null) {
					throw new IOException(STBImage.stbi_failure_reason());
				}

				if (width[0] != expectedWidth || height[0] != expectedHeight) {
					STBImage.stbi_image_free(pixels);
					throw new IOException("Unexpected size in " + path);
				}

				// true: a memória veio do STB e é o STB que a liberta.
				return new NativeImage(NativeImage.Format.RGBA, expectedWidth, expectedHeight, true, MemoryUtil.memAddress(pixels));
			} finally {
				MemoryUtil.memFree(buffer);
			}
		}
	}

	static DynamicTexture texture(NativeImage image) {
		return new SmoothTexture(image);
	}

	/** Enche o ecrã sem deformar, cortando o que sobrar. */
	static void cover(GuiGraphicsExtractor graphics, Identifier texture, int width, int height, int screenWidth, int screenHeight) {
		float scale = Math.max((float) screenWidth / width, (float) screenHeight / height);
		int drawWidth = Math.round(width * scale);
		int drawHeight = Math.round(height * scale);
		int x = (screenWidth - drawWidth) / 2;
		int y = (screenHeight - drawHeight) / 2;
		graphics.blit(texture, x, y, x + drawWidth, y + drawHeight, 0.0f, 1.0f, 0.0f, 1.0f);
	}

	private static final class SmoothTexture extends DynamicTexture {
		SmoothTexture(NativeImage image) {
			super(() -> "Shadow Menu picture", image);
			this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
		}
	}
}
