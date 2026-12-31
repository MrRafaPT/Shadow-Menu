package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.Minecraft;

/** O mesmo que carregar no botão direito uma vez. */
@Mixin(Minecraft.class)
public interface MinecraftAccessor {
	@Invoker("startUseItem")
	void shadowmenu$startUseItem();
}
