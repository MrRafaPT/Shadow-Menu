package shadowmenu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import shadowmenu.base.Live;

@Mixin(Gui.class)
abstract class GuiMixin {
	@WrapOperation(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
	private void shadowmenu$hotbarColor(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!Live.hooks().sprite("hotbar", graphics, pipeline, sprite, x, y, width, height)) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
		}
	}

	@WrapOperation(method = "extractFood", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
	private void shadowmenu$food(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!Live.hooks().sprite("food", graphics, pipeline, sprite, x, y, width, height)) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
		}
	}

	@Inject(method = "extractFood", at = @At("TAIL"))
	private void shadowmenu$saturation(GuiGraphicsExtractor graphics, Player player, int top, int right, CallbackInfo info) {
		Live.hooks().food(graphics, player, top, right);
	}

	@WrapOperation(method = "extractHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
	private void shadowmenu$heart(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!Live.hooks().sprite("heart", graphics, pipeline, sprite, x, y, width, height)) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
		}
	}
}
