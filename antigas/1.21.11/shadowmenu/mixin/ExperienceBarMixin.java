package shadowmenu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.bar.ExperienceBar;
import net.minecraft.util.Identifier;

import shadowmenu.base.Live;

@Mixin(ExperienceBar.class)
abstract class ExperienceBarMixin {
	@WrapOperation(method = "renderBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"))
	private void shadowmenu$xpBackground(DrawContext graphics, RenderPipeline layer, Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!Live.hooks().sprite("xp", graphics, sprite, x, y, width, height)) {
			original.call(graphics, layer, sprite, x, y, width, height);
		}
	}

	@WrapOperation(method = "renderBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIIIIIII)V"))
	private void shadowmenu$xpProgress(DrawContext graphics, RenderPipeline layer, Identifier sprite, int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height, Operation<Void> original) {
		if (!Live.hooks().xpProgress(graphics, textureWidth, textureHeight, u, v, x, y, width, height)) {
			original.call(graphics, layer, sprite, textureWidth, textureHeight, u, v, x, y, width, height);
		}
	}
}
