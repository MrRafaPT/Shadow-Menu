package shadowmenu.base;

import java.util.function.BooleanSupplier;
import net.minecraft.block.Block;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

/** O que cada versão do jogo regista à sua maneira ao arrancar. */
public final class BaseCompat {
	public interface Hud {
		void draw(net.minecraft.client.gui.DrawContext graphics, RenderTickCounter counter);
	}

	public interface World {
		void draw(MatrixStack matrices, VertexConsumerProvider buffers, Vec3d camera, RenderTickCounter counter);
	}

	private BaseCompat() {
	}

	public static KeyBinding keyBinding(String name, int key) {
		return new KeyBinding(name, key, "key.category.shadowmenu.main");
	}

	public static void registerHud(Identifier id, Hud hud) {
		HudLayerRegistrationCallback.EVENT.register(layers -> layers.attachLayerBefore(IdentifiedLayer.CHAT, id, hud::draw));
	}

	public static void onWorldRender(World world) {
		WorldRenderEvents.AFTER_ENTITIES.register(context -> world.draw(context.matrixStack(), context.consumers(), context.camera().getPos(), context.tickCounter()));
	}

	/** Os minérios visíveis têm uma camada com partes transparentes. */
	public static void cutout(Block block) {
		BlockRenderLayerMap.INSTANCE.putBlock(block, RenderLayer.getCutoutMipped());
	}

	/** Esconde o nível do jogo enquanto a resposta for sim. */
	public static void hideLevel(BooleanSupplier hidden) {
		HudLayerRegistrationCallback.EVENT.register(layers -> layers.replaceLayer(IdentifiedLayer.EXPERIENCE_LEVEL, original -> IdentifiedLayer.of(original.id(), (graphics, counter) -> {
			if (!hidden.getAsBoolean()) {
				original.render(graphics, counter);
			}
		})));
	}
}
