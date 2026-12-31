package shadowmenu.client;

import java.util.Set;

import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.util.Identifier;
import net.minecraft.registry.RegistryKey;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.item.equipment.EquipmentAssetKeys;

/**
 * Armadura de diamante e netherite pintada conforme se gasta, com as texturas do pack
 * "PvP Dynamic Armor Durability": verde, amarelo, laranja e vermelho.
 */
public final class ArmorDurability {
	private static final Set<String> PIECES = Set.of("diamond_helmet", "diamond_chestplate", "diamond_leggings", "diamond_boots",
			"netherite_helmet", "netherite_chestplate", "netherite_leggings", "netherite_boots");

	private ArmorDurability() {
	}

	/** 0 = quase nova (fica normal), 4 = quase a partir. Os mesmos limites do pack. */
	private static int level(ItemStack stack) {
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled || !config.armorDurability || !stack.isDamageable()) {
			return 0;
		}

		float damage = (float) stack.getDamage() / stack.getMaxDamage();
		return damage >= 0.85f ? 4 : damage >= 0.7f ? 3 : damage >= 0.5f ? 2 : damage >= 0.2f ? 1 : 0;
	}

	public static RegistryKey<EquipmentAsset> asset(EquipmentModel.LayerType layer, RegistryKey<EquipmentAsset> original, ItemStack stack) {
		boolean diamond = original == EquipmentAssetKeys.DIAMOND;

		if (!diamond && original != EquipmentAssetKeys.NETHERITE
				|| layer != EquipmentModel.LayerType.field_54125 && layer != EquipmentModel.LayerType.field_54126) {
			return original;
		}

		int level = level(stack);
		return level == 0 ? original : RegistryKey.of(EquipmentAssetKeys.REGISTRY_KEY, ShadowMenuClient.id((diamond ? "diamond_" : "netherite_") + level));
	}

	/** Os enfeites tapavam a cor da durabilidade. */
	public static boolean hidesTrim(RegistryKey<EquipmentAsset> asset) {
		return asset.getValue().getNamespace().equals(ShadowMenuClient.MOD_ID);
	}

	public static Identifier itemModel(Identifier original, ItemStack stack) {
		if (original == null || !original.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) || !PIECES.contains(original.getPath())) {
			return original;
		}

		int level = level(stack);
		return level == 0 ? original : ShadowMenuClient.id("armor/" + original.getPath() + "_" + level);
	}
}
