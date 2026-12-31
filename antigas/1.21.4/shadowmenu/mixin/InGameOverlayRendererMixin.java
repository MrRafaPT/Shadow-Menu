package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

import shadowmenu.base.Live;

@Mixin(InGameOverlayRenderer.class)
abstract class InGameOverlayRendererMixin {
	@Inject(method = "renderFireOverlay", at = @At("HEAD"))
	private static void shadowmenu$lowerFire(MatrixStack pose, VertexConsumerProvider buffers, CallbackInfo info) {
		pose.push();
		Live.hooks().fire(pose);
	}

	@Inject(method = "renderFireOverlay", at = @At("RETURN"))
	private static void shadowmenu$restoreFire(MatrixStack pose, VertexConsumerProvider buffers, CallbackInfo info) {
		pose.pop();
	}
}
