package shadowmenu.client;

import shadowmenu.client.compat.Compat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Avisa quando um player te acerta de mais longe do que a arma dele permite.
 * O lag faz os golpes parecerem mais longos, por isso conta a menor distância
 * possível nos últimos instantes: só avisa se nem assim o golpe chegava.
 */
public final class ReachAlerts {
	/** Folga acima do alcance permitido, em blocos. */
	static final double TOLERANCE = 0.3;
	static final long DURATION_MS = 6000;
	private static final int MAX_HISTORY = 20;
	private static final int MAX_ALERTS = 3;
	private static final double TRACK_RANGE_SQ = 24 * 24;

	private record Attacker(Vec3d eye, Vec3d serverEye, double reach) {
	}

	static final class Alert {
		final UUID player;
		final String name;
		double distance;
		double allowed;
		int hits;
		long time;

		Alert(UUID player, String name) {
			this.player = player;
			this.name = name;
		}
	}

	private static final ArrayDeque<Box> OWN_BOXES = new ArrayDeque<>();
	private static final Map<UUID, ArrayDeque<Attacker>> ATTACKERS = new HashMap<>();
	private static final List<Alert> ALERTS = new ArrayList<>();
	private static ClientWorld lastWorld;

	private ReachAlerts() {
	}

	static void tick(MinecraftClient client) {
		if (client.world != lastWorld) {
			lastWorld = client.world;
			OWN_BOXES.clear();
			ATTACKERS.clear();
			ALERTS.clear();
		}

		if (client.world == null || client.player == null || client.isPaused()) {
			return;
		}

		push(OWN_BOXES, client.player.getBoundingBox());
		ATTACKERS.keySet().removeIf(id -> client.world.getPlayerByUuid(id) == null);

		for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
			if (player == client.player) {
				continue;
			}

			if (player.squaredDistanceTo(client.player) > TRACK_RANGE_SQ) {
				ATTACKERS.remove(player.getUuid());
			} else {
				push(ATTACKERS.computeIfAbsent(player.getUuid(), id -> new ArrayDeque<>()), sample(player));
			}
		}
	}

	private static <T> void push(ArrayDeque<T> history, T value) {
		history.addFirst(value);

		if (history.size() > MAX_HISTORY) {
			history.removeLast();
		}
	}

	private static Attacker sample(PlayerEntity player) {
		// Alcance real da arma na mão: as lanças, por exemplo, chegam mais longe.
		double reach = Compat.reach(player);
		Vec3d server = player.getTrackedPosition().getPos();
		return new Attacker(player.getEyePos(), server.add(0, player.getStandingEyeHeight(), 0), reach);
	}

	public static void onDamage(EntityDamageS2CPacket packet) {
		MinecraftClient client = MinecraftClient.getInstance();
		ClientPlayerEntity self = client.player;
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled || !config.alerts.enabled || self == null || client.world == null || packet.comp_1267() != self.getId()) {
			return;
		}

		// Só golpes diretos: flechas, espinhos e explosões não contam.
		boolean melee = packet.comp_1268().matchesKey(DamageTypes.PLAYER_ATTACK) || packet.comp_1268().matchesKey(DamageTypes.MACE_SMASH)
				|| Compat.isSpear(packet.comp_1268());

		if (!melee || packet.comp_1269() != packet.comp_1270()
				|| !(client.world.getEntityById(packet.comp_1269()) instanceof PlayerEntity attacker) || attacker == self) {
			return;
		}

		int window = Math.clamp(5 + (ping(client, self) + ping(client, attacker)) / 50, 5, MAX_HISTORY);
		List<Attacker> attackers = recent(ATTACKERS.get(attacker.getUuid()), window);
		attackers.add(sample(attacker));
		List<Box> boxes = recent(OWN_BOXES, window);
		boxes.add(self.getBoundingBox());

		double distanceSq = Double.MAX_VALUE;
		double allowed = 0;

		for (Attacker sample : attackers) {
			allowed = Math.max(allowed, sample.reach);

			for (Box box : boxes) {
				distanceSq = Math.min(distanceSq, Math.min(box.squaredMagnitude(sample.eye), box.squaredMagnitude(sample.serverEye)));
			}
		}

		double distance = Math.sqrt(distanceSq);

		if (distance > allowed + TOLERANCE) {
			add(attacker.getUuid(), attacker.getNameForScoreboard(), distance, allowed);
		}
	}

	private static <T> List<T> recent(ArrayDeque<T> history, int count) {
		return history == null ? new ArrayList<>() : new ArrayList<>(history.stream().limit(count).toList());
	}

	private static int ping(MinecraftClient client, PlayerEntity player) {
		PlayerListEntry info = client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(player.getUuid());
		return info == null ? 0 : Math.max(0, info.getLatency());
	}

	private static void add(UUID player, String name, double distance, double allowed) {
		List<Alert> visible = visible();
		Alert alert = visible.stream().filter(entry -> entry.player.equals(player)).findFirst().orElse(null);

		if (alert == null) {
			alert = new Alert(player, name);
		}

		// O mais recente fica em cima; mostra sempre o golpe mais longo.
		ALERTS.remove(alert);
		ALERTS.addFirst(alert);
		alert.hits++;
		alert.time = System.currentTimeMillis();

		if (distance > alert.distance) {
			alert.distance = distance;
			alert.allowed = allowed;
		}

		if (ALERTS.size() > MAX_ALERTS) {
			ALERTS.removeLast();
		}
	}

	static List<Alert> visible() {
		long now = System.currentTimeMillis();
		ALERTS.removeIf(alert -> now - alert.time > DURATION_MS);
		return ALERTS;
	}

	/** Exemplo para o ecrã de mover peças. */
	static Alert example() {
		Alert alert = new Alert(new UUID(0, 0), "Rival");
		alert.distance = 4.2;
		alert.allowed = 3.0;
		alert.hits = 2;
		alert.time = System.currentTimeMillis();
		return alert;
	}
}
