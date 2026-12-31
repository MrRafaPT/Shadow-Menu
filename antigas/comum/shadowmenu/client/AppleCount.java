package shadowmenu.client;

import net.minecraft.util.Identifier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Quantidade desenhada na própria textura das maçãs douradas, na hotbar e na mão. */
public final class AppleCount {
	private AppleCount() {
	}

	public static boolean applies(ItemStack stack) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		return config.enabled && config.appleCount && (stack.isOf(Items.field_8463) || stack.isOf(Items.field_8367));
	}

	public static Identifier itemModel(Identifier original, ItemStack stack) {
		boolean vanilla = original.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) && original.getPath().endsWith("golden_apple");
		return vanilla && applies(stack) ? ShadowMenuClient.id("apple/golden_apple") : original;
	}
}
