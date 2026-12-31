package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import shadowmenu.base.HealthHolder;

@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin {
	@Shadow
	@Final
	protected EntityRenderDispatcher dispatcher;

	@Shadow
	public abstract TextRenderer getTextRenderer();

	@Inject(method = "renderLabelIfPresent", at = @At("TAIL"))
	private void shadowmenu$health(EntityRenderState state, Text label, MatrixStack pose, VertexConsumerProvider buffers, int light, CallbackInfo info) {
		Text health = ((HealthHolder) state).shadowmenu$getHealth();

		// A pontuação também passa por aqui; a vida só acompanha o nome.
		if (health == null || label != state.displayName || state.nameLabelPos == null) {
			return;
		}

		TextRenderer font = this.getTextRenderer();
		float x = -font.getWidth(health) / 2.0f;
		pose.push();
		pose.translate(state.nameLabelPos.x, state.nameLabelPos.y + 0.5, state.nameLabelPos.z);
		pose.multiply(this.dispatcher.getRotation());
		pose.scale(0.025f, -0.025f, 0.025f);
		font.draw(health, x, -11.0f, 0x80FFFFFF, false, pose.peek().getPositionMatrix(), buffers, state.sneaking ? TextRenderer.TextLayerType.field_33993 : TextRenderer.TextLayerType.field_33994, 0x40000000, light);

		if (!state.sneaking) {
			font.draw(health, x, -11.0f, 0xFFFFFFFF, false, pose.peek().getPositionMatrix(), buffers, TextRenderer.TextLayerType.field_33993, 0, LightmapTextureManager.applyEmission(light, 2));
		}

		pose.pop();
	}
}
