package shadowmenu.base;

import java.util.function.BooleanSupplier;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

/** O que cada versão do jogo regista à sua maneira ao arrancar. */
public final class BaseCompat {
	private static KeyBinding.Category category;

	public interface Hud {
		void draw(net.minecraft.client.gui.DrawContext graphics, RenderTickCounter counter);
	}

	public interface World {
		void draw(MatrixStack matrices, VertexConsumerProvider buffers, Vec3d camera, RenderTickCounter counter);
	}

	private BaseCompat() {
	}

	public static KeyBinding keyBinding(String name, int key) {
		if (category == null) {
			category = KeyBinding.Category.create(BaseMod.id("main"));
		}

		return new KeyBinding(name, key, category);
	}

	public static void registerHud(Identifier id, Hud hud) {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id, hud::draw);
	}

	public static void onWorldRender(World world) {
		WorldRenderEvents.BEFORE_TRANSLUCENT.register(context -> world.draw(context.matrices(), context.consumers(), context.worldState().cameraRenderState.pos, MinecraftClient.getInstance().getRenderTickCounter()));
	}

	/** Os minérios visíveis têm uma camada com partes transparentes. */
	public static void cutout(Block block) {
		net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap.putBlock(block, net.minecraft.client.render.BlockRenderLayer.field_60925);
	}

	/** Esconde o nível do jogo enquanto a resposta for sim. */
	public static void hideLevel(BooleanSupplier hidden) {
		HudElementRegistry.replaceElement(VanillaHudElements.EXPERIENCE_LEVEL, original -> (graphics, counter) -> {
			if (!hidden.getAsBoolean()) {
				original.render(graphics, counter);
			}
		});
	}
}
