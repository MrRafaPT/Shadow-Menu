package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.client.render.GameRenderer;

import shadowmenu.base.Live;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@ModifyArg(method = "renderFloatingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"), index = 0)
	private float shadowmenu$totemX(float scale) {
		return Live.hooks().popScale(scale);
	}

	@ModifyArg(method = "renderFloatingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"), index = 1)
	private float shadowmenu$totemY(float scale) {
		return Live.hooks().popScale(scale);
	}

	@ModifyArg(method = "renderFloatingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"), index = 2)
	private float shadowmenu$totemZ(float scale) {
		return Live.hooks().popScale(scale);
	}
}
