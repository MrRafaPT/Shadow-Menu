package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import net.minecraft.client.gui.contextualbar.ContextualBarRenderer;

import shadowmenu.base.Live;

/** Número do nível de XP. */
@Mixin(ContextualBarRenderer.class)
interface ContextualBarRendererMixin {
	@ModifyConstant(method = "extractExperienceLevel", constant = @Constant(intValue = 0xFF80FF20))
	private static int shadowmenu$levelColor(int original) {
		return Live.hooks().levelColor(original);
	}
}
