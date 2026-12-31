package shadowmenu.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** As peças de armadura vestidas e quanto falta a cada uma. */
final class ArmorHud {
	static final int WIDTH = 50;
	private static final int ROW = 18;
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.field_6169, EquipmentSlot.field_6174, EquipmentSlot.field_6172, EquipmentSlot.field_6166};

	private ArmorHud() {
	}

	private static List<ItemStack> pieces(MinecraftClient client) {
		List<ItemStack> pieces = new ArrayList<>();

		if (client.player != null) {
			for (EquipmentSlot slot : SLOTS) {
				ItemStack stack = client.player.getEquippedStack(slot);

				if (!stack.isEmpty()) {
					pieces.add(stack);
				}
			}
		}

		// Sem armadura, há um exemplo para se poder arrastar.
		if (pieces.isEmpty() && client.currentScreen instanceof MoveHudScreen) {
			pieces.addAll(List.of(new ItemStack(Items.field_8805), new ItemStack(Items.field_8058), new ItemStack(Items.field_8348), new ItemStack(Items.field_8285)));
		}

		return pieces;
	}

	static int height() {
		return pieces(MinecraftClient.getInstance()).size() * ROW;
	}

	static void extract(DrawContext graphics, MinecraftClient client, ShadowMenuConfig config) {
		List<ItemStack> pieces = pieces(client);

		if (pieces.isEmpty()) {
			return;
		}

		graphics.fill(0, 0, WIDTH, pieces.size() * ROW, Math.round(255 * config.opacity) << 24);
		int y = 0;

		for (ItemStack stack : pieces) {
			graphics.drawItem(stack, 2, y + 1);

			if (stack.isDamageable()) {
				int percent = Math.round(100.0f * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage());
				String text = percent + "%";
				int color = percent > 50 ? 0xFF55FF55 : percent > 20 ? 0xFFFFFF55 : 0xFFFF5555;
				graphics.drawText(client.textRenderer, text, WIDTH - 4 - client.textRenderer.getWidth(text), y + 5, color, false);
			}

			y += ROW;
		}
	}
}
