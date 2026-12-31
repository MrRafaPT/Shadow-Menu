package shadowmenu.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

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

	private record Attacker(Vec3 eye, Vec3 serverEye, double reach) {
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

	private static final ArrayDeque<AABB> OWN_BOXES = new ArrayDeque<>();
	private static final Map<UUID, ArrayDeque<Attacker>> ATTACKERS = new HashMap<>();
	private static final List<Alert> ALERTS = new ArrayList<>();
	private static ClientLevel lastLevel;

	private ReachAlerts() {
	}

	static void tick(Minecraft client) {
		if (client.level != lastLevel) {
			lastLevel = client.level;
			OWN_BOXES.clear();
			ATTACKERS.clear();
			ALERTS.clear();
		}

		if (client.level == null || client.player == null || client.isPaused()) {
			return;
		}

		push(OWN_BOXES, client.player.getBoundingBox());
		ATTACKERS.keySet().removeIf(id -> client.level.getPlayerByUUID(id) == null);

		for (AbstractClientPlayer player : client.level.players()) {
			if (player == client.player) {
				continue;
			}

			if (player.distanceToSqr(client.player) > TRACK_RANGE_SQ) {
				ATTACKERS.remove(player.getUUID());
			} else {
				push(ATTACKERS.computeIfAbsent(player.getUUID(), id -> new ArrayDeque<>()), sample(player));
			}
		}
	}

	private static <T> void push(ArrayDeque<T> history, T value) {
		history.addFirst(value);

		if (history.size() > MAX_HISTORY) {
			history.removeLast();
		}
	}

	private static Attacker sample(Player player) {
		// Alcance real da arma na mão: as lanças, por exemplo, chegam mais longe.
		AttackRange range = player.getAttackRangeWith(player.getMainHandItem());
		double reach = Math.max(range.effectiveMaxRange(player) + range.hitboxMargin(), player.entityInteractionRange());
		Vec3 server = player.getPositionCodec().getBase();
		return new Attacker(player.getEyePosition(), server.add(0, player.getEyeHeight(), 0), reach);
	}

	public static void onDamage(ClientboundDamageEventPacket packet) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer self = client.player;
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled || !config.alerts.enabled || self == null || client.level == null || packet.entityId() != self.getId()) {
			return;
		}

		// Só golpes diretos: flechas, espinhos e explosões não contam.
		boolean melee = packet.sourceType().is(DamageTypes.PLAYER_ATTACK) || packet.sourceType().is(DamageTypes.MACE_SMASH)
				|| packet.sourceType().is(DamageTypes.SPEAR);

		if (!melee || packet.sourceCauseId() != packet.sourceDirectId()
				|| !(client.level.getEntity(packet.sourceCauseId()) instanceof Player attacker) || attacker == self) {
			return;
		}

		int window = Math.clamp(5 + (ping(client, self) + ping(client, attacker)) / 50, 5, MAX_HISTORY);
		List<Attacker> attackers = recent(ATTACKERS.get(attacker.getUUID()), window);
		attackers.add(sample(attacker));
		List<AABB> boxes = recent(OWN_BOXES, window);
		boxes.add(self.getBoundingBox());

		double distanceSq = Double.MAX_VALUE;
		double allowed = 0;

		for (Attacker sample : attackers) {
			allowed = Math.max(allowed, sample.reach);

			for (AABB box : boxes) {
				distanceSq = Math.min(distanceSq, Math.min(box.distanceToSqr(sample.eye), box.distanceToSqr(sample.serverEye)));
			}
		}

		double distance = Math.sqrt(distanceSq);

		if (distance > allowed + TOLERANCE) {
			add(attacker.getUUID(), attacker.getPlainTextName(), distance, allowed);
		}
	}

	private static <T> List<T> recent(ArrayDeque<T> history, int count) {
		return history == null ? new ArrayList<>() : new ArrayList<>(history.stream().limit(count).toList());
	}

	private static int ping(Minecraft client, Player player) {
		PlayerInfo info = client.getConnection() == null ? null : client.getConnection().getPlayerInfo(player.getUUID());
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
