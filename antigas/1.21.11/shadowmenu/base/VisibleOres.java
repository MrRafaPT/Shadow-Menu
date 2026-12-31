package shadowmenu.base;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBlockStateModel;

/**
 * Minérios com um contorno luminoso, com as texturas do pack "VisibleOres". Só mudam os blocos que já
 * se veem: o que está tapado continua tapado.
 */
public final class VisibleOres {
	private static final List<String> ORES = List.of("coal_ore", "copper_ore", "deepslate_coal_ore", "deepslate_copper_ore", "deepslate_diamond_ore", "deepslate_emerald_ore", "deepslate_gold_ore", "deepslate_iron_ore", "deepslate_lapis_ore", "deepslate_redstone_ore", "diamond_ore", "emerald_ore", "gold_ore", "iron_ore", "lapis_ore", "nether_gold_ore", "nether_quartz_ore", "redstone_ore", "gilded_blackstone", "ancient_debris", "raw_iron_block", "raw_copper_block", "raw_gold_block");
	private static final Map<String, ExtraModelKey<BlockStateModel>> KEYS = new HashMap<>();
	private static volatile boolean active;

	private VisibleOres() {
	}

	static void register() {
		// A versão pública não traz as texturas do pack.
		if (VisibleOres.class.getResource("/assets/shadowmenu/models/block/ore/diamond_ore.json") == null) {
			return;
		}

		for (String ore : ORES) {
			KEYS.put(ore, ExtraModelKey.create(() -> "shadowmenu ore " + ore));
			BaseCompat.cutout(Registries.BLOCK.get(Identifier.ofVanilla(ore)));
		}

		ModelLoadingPlugin.register(context -> {
			KEYS.forEach((ore, key) -> context.addModel(key, SimpleUnbakedExtraModel.blockStateModel(BaseMod.id("block/ore/" + ore))));
			context.modifyBlockModelAfterBake().register((model, bake) -> {
				Identifier id = Registries.BLOCK.getId(bake.state().getBlock());
				ExtraModelKey<BlockStateModel> key = id.getNamespace().equals("minecraft") ? KEYS.get(id.getPath()) : null;
				return key == null ? model : new OreModel(model, key);
			});
		});
	}

	public static void set(MinecraftClient client, boolean wanted) {
		if (wanted != active) {
			active = wanted;

			if (client.world != null) {
				client.worldRenderer.reload();
			}
		}
	}

	private static final class OreModel extends WrapperBlockStateModel {
		private final ExtraModelKey<BlockStateModel> key;

		OreModel(BlockStateModel wrapped, ExtraModelKey<BlockStateModel> key) {
			super(wrapped);
			this.key = key;
		}

		private BlockStateModel current() {
			BlockStateModel glowing = active ? ((FabricBakedModelManager) MinecraftClient.getInstance().getBakedModelManager()).getModel(this.key) : null;
			return glowing == null ? this.wrapped : glowing;
		}

		@Override
		public void addParts(Random random, List<BlockModelPart> parts) {
			this.current().addParts(random, parts);
		}

		@Override
		public List<BlockModelPart> getParts(Random random) {
			return this.current().getParts(random);
		}

		@Override
		public void emitQuads(QuadEmitter emitter, BlockRenderView world, BlockPos pos, BlockState state, Random random, Predicate<Direction> cullTest) {
			((FabricBlockStateModel) this.current()).emitQuads(emitter, world, pos, state, random, cullTest);
		}

		@Override
		public Object createGeometryKey(BlockRenderView world, BlockPos pos, BlockState state, Random random) {
			return active ? null : super.createGeometryKey(world, pos, state, random);
		}
	}
}
