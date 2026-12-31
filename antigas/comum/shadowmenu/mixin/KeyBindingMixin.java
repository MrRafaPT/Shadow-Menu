package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import shadowmenu.base.Live;

@Mixin(KeyBinding.class)
abstract class KeyBindingMixin {
	@Inject(method = "onKeyPressed", at = @At("HEAD"))
	private static void shadowmenu$countClick(InputUtil.Key key, CallbackInfo info) {
		Live.hooks().click(key);
	}
}
