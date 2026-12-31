package shadowmenu.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** As peças de armadura vestidas e quanto falta a cada uma. */
final class ArmorHud {
	static final int WIDTH = 50;
	private static final int ROW = 18;
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private ArmorHud() {
	}

	private static List<ItemStack> pieces(Minecraft client) {
		List<ItemStack> pieces = new ArrayList<>();

		if (client.player != null) {
			for (EquipmentSlot slot : SLOTS) {
				ItemStack stack = client.player.getItemBySlot(slot);

				if (!stack.isEmpty()) {
					pieces.add(stack);
				}
			}
		}

		// Sem armadura, há um exemplo para se poder arrastar.
		if (pieces.isEmpty() && client.screen instanceof MoveHudScreen) {
			pieces.addAll(List.of(new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS)));
		}

		return pieces;
	}

	static int height() {
		return pieces(Minecraft.getInstance()).size() * ROW;
	}

	static void extract(GuiGraphicsExtractor graphics, Minecraft client, ShadowMenuConfig config) {
		List<ItemStack> pieces = pieces(client);

		if (pieces.isEmpty()) {
			return;
		}

		graphics.fill(0, 0, WIDTH, pieces.size() * ROW, Math.round(255 * config.opacity) << 24);
		int y = 0;

		for (ItemStack stack : pieces) {
			graphics.item(stack, 2, y + 1);

			if (stack.isDamageableItem()) {
				int percent = Math.round(100.0f * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage());
				String text = percent + "%";
				int color = percent > 50 ? 0xFF55FF55 : percent > 20 ? 0xFFFFFF55 : 0xFFFF5555;
				graphics.text(client.font, text, WIDTH - 4 - client.font.width(text), y + 5, color, false);
			}

			y += ROW;
		}
	}
}
