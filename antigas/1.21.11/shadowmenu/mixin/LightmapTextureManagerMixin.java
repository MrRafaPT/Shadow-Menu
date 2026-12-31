package shadowmenu.mixin;

import org.joml.Vector3f;
import org.joml.Vector3fc;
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

	@ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 0))
	private float shadowmenu$ambientLight(float original) {
		return shadowmenu$fullBright() ? 1.0f : original;
	}

	@ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 4))
	private float shadowmenu$darkness(float original) {
		return shadowmenu$fullBright() ? 0.0f : original;
	}

	@ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 5))
	private float shadowmenu$bossDarkness(float original) {
		return shadowmenu$fullBright() ? 0.0f : original;
	}

	@ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 1))
	private Vector3fc shadowmenu$ambientColor(Vector3fc original) {
		return shadowmenu$fullBright() ? new Vector3f(1.0f) : original;
	}
}
