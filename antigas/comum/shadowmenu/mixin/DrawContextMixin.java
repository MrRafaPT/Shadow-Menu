package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

import shadowmenu.base.Live;

@Mixin(DrawContext.class)
abstract class DrawContextMixin {
	@Inject(method = "drawStackCount", at = @At("HEAD"), cancellable = true)
	private void shadowmenu$hideAppleCount(TextRenderer font, ItemStack stack, int x, int y, String text, CallbackInfo info) {
		if (text == null && Live.hooks().hidesCount(stack)) {
			info.cancel();
		}
	}
}
