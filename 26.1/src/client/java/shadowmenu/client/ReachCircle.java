package shadowmenu.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;

/** Círculo no chão com o alcance de ataque normal de um player (3 blocos). Só desenha: não muda o alcance. */
public final class ReachCircle {
	/** 3.0 blocos, lido do próprio jogo. */
	private static final float RADIUS = (float) Player.DEFAULT_ENTITY_INTERACTION_RANGE;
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

	private static List<Ring> rings = List.of();

	private ReachCircle() {
	}

	static void extract(LevelExtractionContext context) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		Minecraft client = Minecraft.getInstance();

		if (!config.enabled || !config.reachCircle || client.options.hideGui) {
			rings = List.of();
			return;
		}

		List<Ring> found = new ArrayList<>();

		for (AbstractClientPlayer player : context.level().players()) {
			boolean self = player == client.player;

			// Players invisíveis ficam de fora, para o círculo não denunciar onde estão.
			if (self && !config.reachCircleSelf || !self && player.isInvisible() || player.isSpectator() || !player.isAlive()) {
				continue;
			}

			float partialTick = context.deltaTracker().getGameTimeDeltaPartialTick(!context.level().tickRateManager().isEntityFrozen(player));
			Vec3 pos = player.getPosition(partialTick);
			found.add(new Ring(pos.x, pos.y, pos.z, self ? COLOR_SELF : COLOR_OTHERS));
		}

		rings = found;
	}

	static void render(LevelRenderContext context) {
		if (rings.isEmpty()) {
			return;
		}

		Vec3 camera = context.levelState().cameraRenderState.pos;
		RenderType type = RenderTypes.debugQuads();
		VertexConsumer consumer = context.bufferSource().getBuffer(type);
		PoseStack.Pose pose = context.poseStack().last();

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

		context.bufferSource().endBatch(type);
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, int color) {
		consumer.addVertex(pose, x, y, z).setColor(color);
	}
}
