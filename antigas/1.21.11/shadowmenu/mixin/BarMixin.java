package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import net.minecraft.client.gui.hud.bar.Bar;

import shadowmenu.base.Live;

@Mixin(Bar.class)
interface BarMixin {
	@ModifyConstant(method = "drawExperienceLevel", constant = @Constant(intValue = 0xFF80FF20))
	private static int shadowmenu$levelColor(int original) {
		return Live.hooks().levelColor(original);
	}
}
