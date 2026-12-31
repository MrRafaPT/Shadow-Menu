package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;

import shadowmenu.base.Live;

@Mixin(InGameOverlayRenderer.class)
abstract class InGameOverlayRendererMixin {
	@Inject(method = "renderFireOverlay", at = @At("HEAD"))
	private static void shadowmenu$lowerFire(MatrixStack pose, VertexConsumerProvider buffers, Sprite sprite, CallbackInfo info) {
		pose.push();
		Live.hooks().fire(pose);
	}

	@Inject(method = "renderFireOverlay", at = @At("RETURN"))
	private static void shadowmenu$restoreFire(MatrixStack pose, VertexConsumerProvider buffers, Sprite sprite, CallbackInfo info) {
		pose.pop();
	}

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
