package shadowmenu.client;

import java.util.Locale;
import java.util.function.Predicate;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import shadowmenu.base.Live;
import shadowmenu.mixin.MinecraftAccessor;

/**
 * Uma tecla por item: troca para ele na hotbar, usa-o como o botão direito e volta ao que estava na mão.
 * Comer e beber só continua enquanto a tecla estiver carregada.
 */
final class QuickUse {
	enum Item {
		PEARL(stack -> stack.is(Items.ENDER_PEARL)),
		WIND_CHARGE(stack -> stack.is(Items.WIND_CHARGE)),
		GOLDEN_APPLE(stack -> stack.is(Items.GOLDEN_APPLE)),
		ENCHANTED_APPLE(stack -> stack.is(Items.ENCHANTED_GOLDEN_APPLE)),
		SPLASH_POTION(stack -> stack.is(Items.SPLASH_POTION));

		private final Predicate<ItemStack> matches;
		KeyMapping mapping;

		Item(Predicate<ItemStack> matches) {
			this.matches = matches;
		}

		String key() {
			return "key.shadowmenu.quick." + this.name().toLowerCase(Locale.ROOT);
		}
	}

	private enum Step {
		IDLE, USE, HOLD, RETURN
	}

	private static Step step = Step.IDLE;
	private static Item current;
	private static LocalPlayer owner;
	private static int slot;
	private static int previous;

	private QuickUse() {
	}

	/** Todas sem tecla de origem, para não mexer nas que já existem. */
	static void start(KeyMapping.Category category) {
		for (Item item : Item.values()) {
			item.mapping = Live.key(item.key(), InputConstants.UNKNOWN.getValue(), category);
		}
	}

	/** Larga o item antes de esta versão ser trocada por outra. */
	static void stop(Minecraft client) {
		if (step == Step.HOLD) {
			client.options.keyUse.setDown(false);
		}

		step = Step.IDLE;
	}

	static void tick(Minecraft client) {
		LocalPlayer player = client.player;
		ShadowMenuConfig config = ShadowMenuConfig.get();

		// Ao morrer ou mudar de mundo não há nada a que voltar.
		if (player == null || player != owner || !player.isAlive()) {
			if (step == Step.HOLD) {
				client.options.keyUse.setDown(false);
			}

			step = Step.IDLE;
			owner = player;
		}

		Item pressed = null;

		for (Item item : Item.values()) {
			while (item.mapping.consumeClick()) {
				pressed = item;
			}
		}

		if (player == null) {
			return;
		}

		// Se entretanto se trocou de item à mão, essa escolha é que vale.
		if (step != Step.IDLE && player.getInventory().getSelectedSlot() != slot) {
			if (step == Step.HOLD) {
				client.options.keyUse.setDown(false);
			}

			step = Step.IDLE;
		}

		switch (step) {
		case IDLE -> {
			if (pressed != null && config.enabled && config.quickUse && client.screen == null) {
				start(player, pressed);
			}
		}
		case USE -> use(client, player);
		case HOLD -> {
			if (!player.isUsingItem()) {
				client.options.keyUse.setDown(false);
				step = Step.RETURN;
			} else if (!current.mapping.isDown() || client.screen != null) {
				client.options.keyUse.setDown(false);
				client.gameMode.releaseUsingItem(player);
				step = Step.RETURN;
			}
		}
		case RETURN -> {
			player.getInventory().setSelectedSlot(previous);
			step = Step.IDLE;
		}
		}
	}

	private static void start(LocalPlayer player, Item item) {
		if (player.isSpectator() || player.isUsingItem()) {
			return;
		}

		int found = find(player, item);

		if (found < 0) {
			player.sendOverlayMessage(Component.translatable("shadowmenu.quick.missing", Component.translatable(item.key())));
			return;
		}

		if (player.getCooldowns().isOnCooldown(player.getInventory().getItem(found))) {
			return;
		}

		current = item;
		previous = player.getInventory().getSelectedSlot();
		slot = found;
		player.getInventory().setSelectedSlot(found);
		step = Step.USE;
	}

	/** Só na hotbar; se já estiver na mão, usa esse. */
	private static int find(LocalPlayer player, Item item) {
		int selected = player.getInventory().getSelectedSlot();

		if (item.matches.test(player.getInventory().getItem(selected))) {
			return selected;
		}

		for (int i = 0; i < 9; i++) {
			if (item.matches.test(player.getInventory().getItem(i))) {
				return i;
			}
		}

		return -1;
	}

	private static void use(Minecraft client, LocalPlayer player) {
		step = Step.RETURN;

		if (client.screen != null || !current.matches.test(player.getMainHandItem())) {
			return;
		}

		((MinecraftAccessor) client).shadowmenu$startUseItem();

		if (player.isUsingItem()) {
			client.options.keyUse.setDown(true);
			step = Step.HOLD;
		}
	}
}
