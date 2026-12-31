package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

import shadowmenu.base.Live;

@Mixin(GuiGraphicsExtractor.class)
abstract class GuiGraphicsExtractorMixin {
	/** O número já está na textura da maçã; sem isto aparecia duas vezes. */
	@Inject(method = "itemCount", at = @At("HEAD"), cancellable = true)
	private void shadowmenu$hideAppleCount(Font font, ItemStack stack, int x, int y, String text, CallbackInfo info) {
		if (text == null && Live.hooks().hidesCount(stack)) {
			info.cancel();
		}
	}
}
