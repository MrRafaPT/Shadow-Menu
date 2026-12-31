package shadowmenu.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;

/** Fogo, escudo e totem mais pequenos na primeira pessoa, para não taparem a vista. */
public final class SmallView {
	private static final float ITEM_SCALE = 0.55f;
	private static final float ITEM_DROP = -0.12f;
	private static final float HAND_SCALE = 0.6f;
	private static final float HAND_LIFT = 0.06f;
	private static final float FIRE_DROP = -0.3f;
	private static final float TOTEM_POP_SCALE = 0.35f;

	private SmallView() {
	}

	private static boolean enabled(boolean option) {
		return ShadowMenuConfig.get().enabled && option;
	}

	public static void fire(PoseStack pose) {
		if (enabled(ShadowMenuConfig.get().smallFire)) {
			pose.translate(0, FIRE_DROP, 0);
		}
	}

	public static void item(PoseStack pose, ItemStack stack, ItemDisplayContext context) {
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled || !context.firstPerson()) {
			return;
		}

		if (stack.getItem() instanceof ShieldItem && config.smallShield || stack.is(Items.TOTEM_OF_UNDYING) && config.smallTotem) {
			pose.translate(0, ITEM_DROP, 0);
			pose.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
		} else if (config.smallItems) {
			// Um pouco acima, para blocos e comida não ficarem escondidos no fundo do ecrã.
			pose.translate(0, HAND_LIFT, 0);
			pose.scale(HAND_SCALE, HAND_SCALE, HAND_SCALE);
		}
	}

	/** Animação do totem no meio do ecrã. */
	public static float popScale(float original) {
		return enabled(ShadowMenuConfig.get().smallTotem) ? original * TOTEM_POP_SCALE : original;
	}
}
