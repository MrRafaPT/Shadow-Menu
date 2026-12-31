package shadowmenu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import java.util.function.Function;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

import shadowmenu.base.Live;

@Mixin(InGameHud.class)
abstract class InGameHudMixin {
	@WrapOperation(method = "renderHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Ljava/util/function/Function;Lnet/minecraft/util/Identifier;IIII)V"))
	private void shadowmenu$hotbarColor(DrawContext graphics, Function<Identifier, RenderLayer> layer, Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!Live.hooks().sprite("hotbar", graphics, sprite, x, y, width, height)) {
			original.call(graphics, layer, sprite, x, y, width, height);
		}
	}

	@WrapOperation(method = "renderFood", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Ljava/util/function/Function;Lnet/minecraft/util/Identifier;IIII)V"))
	private void shadowmenu$food(DrawContext graphics, Function<Identifier, RenderLayer> layer, Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!Live.hooks().sprite("food", graphics, sprite, x, y, width, height)) {
			original.call(graphics, layer, sprite, x, y, width, height);
		}
	}

	@Inject(method = "renderFood", at = @At("TAIL"))
	private void shadowmenu$saturation(DrawContext graphics, PlayerEntity player, int top, int right, CallbackInfo info) {
		Live.hooks().food(graphics, player, top, right);
	}

	@WrapOperation(method = "drawHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Ljava/util/function/Function;Lnet/minecraft/util/Identifier;IIII)V"))
	private void shadowmenu$heart(DrawContext graphics, Function<Identifier, RenderLayer> layer, Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!Live.hooks().sprite("heart", graphics, sprite, x, y, width, height)) {
			original.call(graphics, layer, sprite, x, y, width, height);
		}
	}

	@WrapOperation(method = "renderExperienceBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Ljava/util/function/Function;Lnet/minecraft/util/Identifier;IIII)V"))
	private void shadowmenu$xpBackground(DrawContext graphics, Function<Identifier, RenderLayer> layer, Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
		if (!Live.hooks().sprite("xp", graphics, sprite, x, y, width, height)) {
			original.call(graphics, layer, sprite, x, y, width, height);
		}
	}

	@WrapOperation(method = "renderExperienceBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Ljava/util/function/Function;Lnet/minecraft/util/Identifier;IIIIIIII)V"))
	private void shadowmenu$xpProgress(DrawContext graphics, Function<Identifier, RenderLayer> layer, Identifier sprite, int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height, Operation<Void> original) {
		if (!Live.hooks().xpProgress(graphics, textureWidth, textureHeight, u, v, x, y, width, height)) {
			original.call(graphics, layer, sprite, textureWidth, textureHeight, u, v, x, y, width, height);
		}
	}

	@ModifyConstant(method = "renderExperienceLevel", constant = @Constant(intValue = 0x80FF20))
	private int shadowmenu$levelColor(int original) {
		return Live.hooks().levelColor(original);
	}
}
