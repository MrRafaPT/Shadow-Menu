package shadowmenu.client;

import java.util.Set;

import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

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

		if (!config.enabled || !config.armorDurability || !stack.isDamageableItem()) {
			return 0;
		}

		float damage = (float) stack.getDamageValue() / stack.getMaxDamage();
		return damage >= 0.85f ? 4 : damage >= 0.7f ? 3 : damage >= 0.5f ? 2 : damage >= 0.2f ? 1 : 0;
	}

	public static ResourceKey<EquipmentAsset> asset(EquipmentClientInfo.LayerType layer, ResourceKey<EquipmentAsset> original, ItemStack stack) {
		boolean diamond = original == EquipmentAssets.DIAMOND;

		if (!diamond && original != EquipmentAssets.NETHERITE
				|| layer != EquipmentClientInfo.LayerType.HUMANOID && layer != EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS) {
			return original;
		}

		int level = level(stack);
		return level == 0 ? original : ResourceKey.create(EquipmentAssets.ROOT_ID, ShadowMenuClient.id((diamond ? "diamond_" : "netherite_") + level));
	}

	/** Os enfeites tapavam a cor da durabilidade. */
	public static boolean hidesTrim(ResourceKey<EquipmentAsset> asset) {
		return asset.identifier().getNamespace().equals(ShadowMenuClient.MOD_ID);
	}

	public static Identifier itemModel(Identifier original, ItemStack stack) {
		if (original == null || !original.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) || !PIECES.contains(original.getPath())) {
			return original;
		}

		int level = level(stack);
		return level == 0 ? original : ShadowMenuClient.id("armor/" + original.getPath() + "_" + level);
	}
}
