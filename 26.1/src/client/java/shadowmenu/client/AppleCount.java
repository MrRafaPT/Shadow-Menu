package shadowmenu.client;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Quantidade desenhada na própria textura das maçãs douradas, na hotbar e na mão. */
public final class AppleCount {
	private AppleCount() {
	}

	public static boolean applies(ItemStack stack) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		return config.enabled && config.appleCount && (stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE));
	}

	public static Identifier itemModel(Identifier original, ItemStack stack) {
		boolean vanilla = original.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) && original.getPath().endsWith("golden_apple");
		return vanilla && applies(stack) ? ShadowMenuClient.id("apple/golden_apple") : original;
	}
}
