package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import shadowmenu.base.Live;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
	@ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
	private Screen shadowmenu$home(Screen screen) {
		return Live.hooks().screen(screen);
	}
}
