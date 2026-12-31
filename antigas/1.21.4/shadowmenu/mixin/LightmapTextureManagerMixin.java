package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.client.render.LightmapTextureManager;

import shadowmenu.base.Live;

/** Luz máxima em todo o lado, sem escurecer. */
@Mixin(LightmapTextureManager.class)
abstract class LightmapTextureManagerMixin {
	@Unique
	private static boolean shadowmenu$fullBright() {
		return Live.hooks().fullBright();
	}

	@ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gl/Uniform;set(F)V", ordinal = 0))
	private float shadowmenu$ambientLight(float original) {
		return shadowmenu$fullBright() ? 1.0f : original;
	}

	@ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gl/Uniform;set(F)V", ordinal = 4))
	private float shadowmenu$darkness(float original) {
		return shadowmenu$fullBright() ? 0.0f : original;
	}

	@ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gl/Uniform;set(F)V", ordinal = 5))
	private float shadowmenu$bossDarkness(float original) {
		return shadowmenu$fullBright() ? 0.0f : original;
	}
}
