package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;

import shadowmenu.base.Live;

/** Full Bright: tudo com a luz no máximo, como no pack "Fullbright UB". */
@Mixin(LightmapRenderStateExtractor.class)
abstract class LightmapRenderStateExtractorMixin {
	@Inject(method = "extract", at = @At("TAIL"))
	private void shadowmenu$fullBright(LightmapRenderState state, float partialTick, CallbackInfo info) {
		if (state.needsUpdate && Live.hooks().fullBright()) {
			state.ambientColor = LightmapRenderStateExtractor.WHITE;
			state.darknessEffectScale = 0;
			state.bossOverlayWorldDarkening = 0;
		}
	}
}
