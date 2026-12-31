package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import shadowmenu.base.HealthHolder;

@Mixin(PlayerEntityRenderer.class)
abstract class PlayerEntityRendererMixin {
	@Inject(method = "method_4213(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V", at = @At("TAIL"))
	private void shadowmenu$health(PlayerEntityRenderState state, MatrixStack pose, OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo info) {
		Text health = ((HealthHolder) state).shadowmenu$getHealth();

		if (health != null && state.displayName != null && state.nameLabelPos != null) {
			// Uma linha acima do nome; com pontuação por baixo, o nome já está uma linha mais alto.
			int line = -11 - (state.playerName != null ? 10 : 0);
			queue.submitLabel(pose, state.nameLabelPos, line, health, !state.sneaking, state.light, state.squaredDistanceToCamera, camera);
		}
	}
}
