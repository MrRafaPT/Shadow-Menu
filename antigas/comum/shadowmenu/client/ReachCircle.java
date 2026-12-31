package shadowmenu.client;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import shadowmenu.client.compat.Compat;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.util.math.MatrixStack;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Círculo no chão com o alcance de ataque normal de um player (3 blocos). Só desenha: não muda o alcance. */
public final class ReachCircle {
	/** 3.0 blocos, lido do próprio jogo. */
	private static final float RADIUS = 3.0f;
	private static final int SEGMENTS = 72;
	private static final float THICKNESS = 0.06f;
	private static final float LIFT = 0.03f;
	private static final int COLOR_OTHERS = 0xE6FF4040;
	private static final int COLOR_SELF = 0xE640D0FF;
	private static final float[] COS = new float[SEGMENTS + 1];
	private static final float[] SIN = new float[SEGMENTS + 1];

	static {
		for (int i = 0; i <= SEGMENTS; i++) {
			double angle = Math.PI * 2 * (i % SEGMENTS) / SEGMENTS;
			COS[i] = (float) Math.cos(angle);
			SIN[i] = (float) Math.sin(angle);
		}
	}

	private record Ring(double x, double y, double z, int color) {
	}

	private ReachCircle() {
	}

	private static List<Ring> rings(MinecraftClient client, RenderTickCounter counter) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		List<Ring> found = new ArrayList<>();

		if (!config.enabled || !config.reachCircle || client.options.hudHidden || client.world == null) {
			return found;
		}

		for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
			boolean self = player == client.player;

			if (self && !config.reachCircleSelf || !self && player.isInvisible() || player.isSpectator() || !player.isAlive()) {
				continue;
			}

			Vec3d pos = player.getLerpedPos(Compat.tickProgress(counter, !client.world.getTickManager().shouldSkipTick(player)));
			found.add(new Ring(pos.x, pos.y, pos.z, self ? COLOR_SELF : COLOR_OTHERS));
		}

		return found;
	}

	static void render(MatrixStack matrices, VertexConsumerProvider buffers, Vec3d camera, RenderTickCounter counter) {
		List<Ring> rings = rings(MinecraftClient.getInstance(), counter);

		if (rings.isEmpty()) {
			return;
		}

		RenderLayer layer = Compat.debugQuads();
		VertexConsumer consumer = buffers.getBuffer(layer);
		MatrixStack.Entry pose = matrices.peek();

		for (Ring ring : rings) {
			float x = (float) (ring.x - camera.x);
			float y = (float) (ring.y - camera.y) + LIFT;
			float z = (float) (ring.z - camera.z);
			float inner = RADIUS - THICKNESS;

			for (int i = 0; i < SEGMENTS; i++) {
				// Faixa deitada no chão.
				vertex(consumer, pose, x + COS[i] * inner, y, z + SIN[i] * inner, ring.color);
				vertex(consumer, pose, x + COS[i] * RADIUS, y, z + SIN[i] * RADIUS, ring.color);
				vertex(consumer, pose, x + COS[i + 1] * RADIUS, y, z + SIN[i + 1] * RADIUS, ring.color);
				vertex(consumer, pose, x + COS[i + 1] * inner, y, z + SIN[i + 1] * inner, ring.color);
				// Faixa em pé, para se ver bem ao longe.
				vertex(consumer, pose, x + COS[i] * RADIUS, y, z + SIN[i] * RADIUS, ring.color);
				vertex(consumer, pose, x + COS[i] * RADIUS, y + THICKNESS, z + SIN[i] * RADIUS, ring.color);
				vertex(consumer, pose, x + COS[i + 1] * RADIUS, y + THICKNESS, z + SIN[i + 1] * RADIUS, ring.color);
				vertex(consumer, pose, x + COS[i + 1] * RADIUS, y, z + SIN[i + 1] * RADIUS, ring.color);
			}
		}

		if (buffers instanceof VertexConsumerProvider.Immediate immediate) {
			immediate.draw(layer);
		}
	}

	private static void vertex(VertexConsumer consumer, MatrixStack.Entry pose, float x, float y, float z, int color) {
		consumer.vertex(pose, x, y, z).color(color);
	}
}
