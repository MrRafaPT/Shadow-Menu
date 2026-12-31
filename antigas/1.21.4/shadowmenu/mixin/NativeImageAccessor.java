package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.texture.NativeImage;

/** Nesta versão o construtor que recebe os pixéis já prontos é privado. */
@Mixin(NativeImage.class)
public interface NativeImageAccessor {
	@Invoker("<init>")
	static NativeImage shadowmenu$create(NativeImage.Format format, int width, int height, boolean useStb, long pixels) {
		throw new AssertionError();
	}
}
