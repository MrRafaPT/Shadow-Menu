package shadowmenu.client;

import shadowmenu.client.compat.Compat;
import java.util.Locale;
import java.util.function.Predicate;

import net.minecraft.client.util.InputUtil;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import shadowmenu.base.Live;
import shadowmenu.mixin.MinecraftClientAccessor;

/**
 * Uma tecla por item: troca para ele na hotbar, usa-o como o botão direito e volta ao que estava na mão.
 * Comer e beber só continua enquanto a tecla estiver carregada.
 */
final class QuickUse {
	enum Item {
		PEARL(stack -> stack.isOf(Items.field_8634)),
		WIND_CHARGE(stack -> stack.isOf(Items.field_49098)),
		GOLDEN_APPLE(stack -> stack.isOf(Items.field_8463)),
		ENCHANTED_APPLE(stack -> stack.isOf(Items.field_8367)),
		SPLASH_POTION(stack -> stack.isOf(Items.field_8436));

		private final Predicate<ItemStack> matches;
		KeyBinding mapping;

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
	private static ClientPlayerEntity owner;
	private static int slot;
	private static int previous;

	private QuickUse() {
	}

	/** Todas sem tecla de origem, para não mexer nas que já existem. */
	static void start() {
		for (Item item : Item.values()) {
			item.mapping = Live.key(item.key(), InputUtil.UNKNOWN_KEY.getCode());
		}
	}

	/** Larga o item antes de esta versão ser trocada por outra. */
	static void stop(MinecraftClient client) {
		if (step == Step.HOLD) {
			client.options.useKey.setPressed(false);
		}

		step = Step.IDLE;
	}

	static void tick(MinecraftClient client) {
		ClientPlayerEntity player = client.player;
		ShadowMenuConfig config = ShadowMenuConfig.get();

		// Ao morrer ou mudar de mundo não há nada a que voltar.
		if (player == null || player != owner || !player.isAlive()) {
			if (step == Step.HOLD) {
				client.options.useKey.setPressed(false);
			}

			step = Step.IDLE;
			owner = player;
		}

		Item pressed = null;

		for (Item item : Item.values()) {
			while (item.mapping.wasPressed()) {
				pressed = item;
			}
		}

		if (player == null) {
			return;
		}

		// Se entretanto se trocou de item à mão, essa escolha é que vale.
		if (step != Step.IDLE && Compat.selectedSlot(player) != slot) {
			if (step == Step.HOLD) {
				client.options.useKey.setPressed(false);
			}

			step = Step.IDLE;
		}

		switch (step) {
		case IDLE -> {
			if (pressed != null && config.enabled && config.quickUse && client.currentScreen == null) {
				start(player, pressed);
			}
		}
		case USE -> use(client, player);
		case HOLD -> {
			if (!player.isUsingItem()) {
				client.options.useKey.setPressed(false);
				step = Step.RETURN;
			} else if (!current.mapping.isPressed() || client.currentScreen != null) {
				client.options.useKey.setPressed(false);
				client.interactionManager.stopUsingItem(player);
				step = Step.RETURN;
			}
		}
		case RETURN -> {
			player.getInventory().setSelectedSlot(previous);
			step = Step.IDLE;
		}
		}
	}

	private static void start(ClientPlayerEntity player, Item item) {
		if (player.isSpectator() || player.isUsingItem()) {
			return;
		}

		int found = find(player, item);

		if (found < 0) {
			player.sendMessage(Text.translatable("shadowmenu.quick.missing", Text.translatable(item.key())), true);
			return;
		}

		if (player.getItemCooldownManager().isCoolingDown(player.getInventory().getStack(found))) {
			return;
		}

		current = item;
		previous = Compat.selectedSlot(player);
		slot = found;
		player.getInventory().setSelectedSlot(found);
		step = Step.USE;
	}

	/** Só na hotbar; se já estiver na mão, usa esse. */
	private static int find(ClientPlayerEntity player, Item item) {
		int selected = Compat.selectedSlot(player);

		if (item.matches.test(player.getInventory().getStack(selected))) {
			return selected;
		}

		for (int i = 0; i < 9; i++) {
			if (item.matches.test(player.getInventory().getStack(i))) {
				return i;
			}
		}

		return -1;
	}

	private static void use(MinecraftClient client, ClientPlayerEntity player) {
		step = Step.RETURN;

		if (client.currentScreen != null || !current.matches.test(player.getMainHandStack())) {
			return;
		}

		((MinecraftClientAccessor) client).shadowmenu$startUseItem();

		if (player.isUsingItem()) {
			client.options.useKey.setPressed(true);
			step = Step.HOLD;
		}
	}
}
