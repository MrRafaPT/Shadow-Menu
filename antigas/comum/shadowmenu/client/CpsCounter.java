package shadowmenu.client;

import java.util.ArrayDeque;

import net.minecraft.client.util.InputUtil;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

/** Cliques por segundo: quantos cliques houve no último segundo. */
public final class CpsCounter {
	private static final long SECOND = 1_000_000_000L;
	private static final ArrayDeque<Long> ATTACK = new ArrayDeque<>();
	private static final ArrayDeque<Long> USE = new ArrayDeque<>();

	private CpsCounter() {
	}

	/** Chamado pelo jogo em cada clique, por isso não falha cliques mesmo com poucos FPS. */
	public static void onClick(InputUtil.Key key) {
		MinecraftClient client = MinecraftClient.getInstance();

		if (client == null || client.options == null) {
			return;
		}

		record(ATTACK, client.options.attackKey, key);
		record(USE, client.options.useKey, key);
	}

	private static void record(ArrayDeque<Long> clicks, KeyBinding mapping, InputUtil.Key key) {
		if (key.equals(KeyBindingHelper.getBoundKeyOf(mapping))) {
			clicks.addLast(System.nanoTime());
		}
	}

	static int attack() {
		return count(ATTACK);
	}

	static int use() {
		return count(USE);
	}

	private static int count(ArrayDeque<Long> clicks) {
		long now = System.nanoTime();

		while (!clicks.isEmpty() && now - clicks.peekFirst() > SECOND) {
			clicks.removeFirst();
		}

		return clicks.size();
	}
}
