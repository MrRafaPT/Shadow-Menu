package shadowmenu.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import shadowmenu.base.Live;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
	private static final String SCALE = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V";

	@Inject(method = "renderFire", at = @At("HEAD"))
	private static void shadowmenu$lowerFire(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo info) {
		pose.pushPose();
		Live.hooks().fire(pose);
	}

	@Inject(method = "renderFire", at = @At("RETURN"))
	private static void shadowmenu$restoreFire(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo info) {
		pose.popPose();
	}

	@ModifyArg(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = SCALE), index = 0)
	private float shadowmenu$totemX(float scale) {
		return Live.hooks().popScale(scale);
	}

	@ModifyArg(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = SCALE), index = 1)
	private float shadowmenu$totemY(float scale) {
		return Live.hooks().popScale(scale);
	}

	@ModifyArg(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = SCALE), index = 2)
	private float shadowmenu$totemZ(float scale) {
		return Live.hooks().popScale(scale);
	}
}
