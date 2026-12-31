package shadowmenu.client;

import java.util.ArrayDeque;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

/** Cliques por segundo: quantos cliques houve no último segundo. */
public final class CpsCounter {
	private static final long SECOND = 1_000_000_000L;
	private static final ArrayDeque<Long> ATTACK = new ArrayDeque<>();
	private static final ArrayDeque<Long> USE = new ArrayDeque<>();

	private CpsCounter() {
	}

	/** Chamado pelo jogo em cada clique, por isso não falha cliques mesmo com poucos FPS. */
	public static void onClick(InputConstants.Key key) {
		Minecraft client = Minecraft.getInstance();

		if (client == null || client.options == null) {
			return;
		}

		record(ATTACK, client.options.keyAttack, key);
		record(USE, client.options.keyUse, key);
	}

	private static void record(ArrayDeque<Long> clicks, KeyMapping mapping, InputConstants.Key key) {
		if (key.equals(KeyMappingHelper.getBoundKeyOf(mapping))) {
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
