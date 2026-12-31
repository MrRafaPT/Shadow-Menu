package shadowmenu.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;

import shadowmenu.base.BaseMod;

@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin {
	@Inject(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;I)V", at = @At("TAIL"))
	private void shadowmenu$health(EntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, int offset, CallbackInfo info) {
		Component health = ((FabricRenderState) state).getData(BaseMod.HEALTH);

		if (health != null && state.nameTag != null && state.nameTagAttachment != null) {
			// Uma linha acima do nome; se houver pontuação por baixo, o nome já subiu uma.
			int line = offset - 11 - (state.scoreText != null ? 10 : 0);
			collector.submitNameTag(pose, state.nameTagAttachment, line, health, !state.isDiscrete, state.lightCoords, state.distanceToCameraSq, camera);
		}
	}
}
