package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.MinecraftClient;

/** O mesmo que carregar no botão direito uma vez. */
@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor {
	@Invoker("doItemUse")
	void shadowmenu$startUseItem();
}
