package shadowmenu.client;

import java.util.ArrayDeque;

import net.minecraft.client.MinecraftClient;
import net.minecraft.server.integrated.IntegratedServer;

/**
 * TPS. Em singleplayer lê o valor real do servidor interno. Em multiplayer estima-o:
 * o servidor envia a hora do mundo de 20 em 20 ticks, e daí se mede quantos ticks passaram por segundo.
 */
public final class TpsTracker {
	private record Sample(long gameTime, long nanos) {
	}

	private static final int MAX_SAMPLES = 11;
	private static final long STALE_NANOS = 15_000_000_000L;
	private static final ArrayDeque<Sample> SAMPLES = new ArrayDeque<>();
	private static Object lastConnection;

	private TpsTracker() {
	}

	public static void onServerTime(Object connection, long gameTime) {
		onServerTime(connection, gameTime, System.nanoTime());
	}

	static void onServerTime(Object connection, long gameTime, long now) {
		Sample last = SAMPLES.peekLast();

		// Outro servidor ou outro mundo: a contagem recomeça.
		if (connection != lastConnection || last != null && (gameTime < last.gameTime || gameTime - last.gameTime > 400)) {
			SAMPLES.clear();
			lastConnection = connection;
			last = null;
		}

		// Pacotes extra (por exemplo, ao usar /time) sem ticks pelo meio não trazem informação.
		if (last != null && gameTime - last.gameTime < 10) {
			return;
		}

		SAMPLES.addLast(new Sample(gameTime, now));

		if (SAMPLES.size() > MAX_SAMPLES) {
			SAMPLES.removeFirst();
		}
	}

	/** @return o TPS, ou -1 enquanto não houver dados suficientes. */
	static float tps(MinecraftClient client) {
		if (client.world == null) {
			return -1.0f;
		}

		IntegratedServer server = client.getServer();
		float target = client.world.getTickManager().getTickRate();

		if (server != null) {
			long average = server.getAverageNanosPerTick();
			return average <= 0 ? target : Math.min(target, 1.0e9f / average);
		}

		if (client.getNetworkHandler() != lastConnection) {
			return -1.0f;
		}

		return estimate(target, System.nanoTime());
	}

	static float estimate(float target, long now) {
		if (SAMPLES.size() < 3 || now - SAMPLES.getLast().nanos > STALE_NANOS) {
			return -1.0f;
		}

		Sample first = SAMPLES.getFirst();
		Sample last = SAMPLES.getLast();
		float measured = (last.gameTime - first.gameTime) * 1.0e9f / Math.max(1L, last.nanos - first.nanos);
		return Math.min(target, measured);
	}
}
