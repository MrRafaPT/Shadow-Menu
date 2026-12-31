package shadowmenu.base;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.WrapperBakedModel;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;

/**
 * Minérios com um contorno luminoso, com as texturas do pack "VisibleOres". Só mudam os blocos que já
 * se veem: o que está tapado continua tapado.
 */
public final class VisibleOres {
	private static final List<String> ORES = List.of("coal_ore", "copper_ore", "deepslate_coal_ore", "deepslate_copper_ore", "deepslate_diamond_ore", "deepslate_emerald_ore", "deepslate_gold_ore", "deepslate_iron_ore", "deepslate_lapis_ore", "deepslate_redstone_ore", "diamond_ore", "emerald_ore", "gold_ore", "iron_ore", "lapis_ore", "nether_gold_ore", "nether_quartz_ore", "redstone_ore", "gilded_blackstone", "ancient_debris", "raw_iron_block", "raw_copper_block", "raw_gold_block");
	private static volatile boolean active;

	private VisibleOres() {
	}

	static void register() {
		// A versão pública não traz as texturas do pack.
		if (VisibleOres.class.getResource("/assets/shadowmenu/models/block/ore/diamond_ore.json") == null) {
			return;
		}

		for (String ore : ORES) {
			BaseCompat.cutout(Registries.BLOCK.get(Identifier.ofVanilla(ore)));
		}

		ModelLoadingPlugin.register(context -> {
			context.addModels(ORES.stream().map(VisibleOres::modelId).toList());
			context.modifyBlockModelAfterBake().register((model, bake) -> {
				Identifier id = bake.id().comp_2875();
				return id.getNamespace().equals("minecraft") && ORES.contains(id.getPath()) ? new OreModel(model, modelId(id.getPath())) : model;
			});
		});
	}

	private static Identifier modelId(String ore) {
		return BaseMod.id("block/ore/" + ore);
	}

	public static void set(MinecraftClient client, boolean wanted) {
		if (wanted != active) {
			active = wanted;

			if (client.world != null) {
				client.worldRenderer.reload();
			}
		}
	}

	private static final class OreModel extends WrapperBakedModel implements FabricBakedModel {
		private final Identifier glowing;

		OreModel(BakedModel wrapped, Identifier glowing) {
			super(wrapped);
			this.glowing = glowing;
		}

		private BakedModel current() {
			BakedModel model = active ? ((FabricBakedModelManager) MinecraftClient.getInstance().getBakedModelManager()).getModel(this.glowing) : null;
			return model == null ? this.wrapped : model;
		}

		@Override
		public List<BakedQuad> getQuads(BlockState state, Direction face, Random random) {
			return this.current().getQuads(state, face, random);
		}

		@Override
		public boolean useAmbientOcclusion() {
			return this.current().useAmbientOcclusion();
		}

		@Override
		public boolean isVanillaAdapter() {
			return ((FabricBakedModel) this.current()).isVanillaAdapter();
		}

		@Override
		public void emitBlockQuads(QuadEmitter emitter, BlockRenderView world, BlockState state, BlockPos pos, Supplier<Random> random, Predicate<Direction> cullTest) {
			((FabricBakedModel) this.current()).emitBlockQuads(emitter, world, state, pos, random, cullTest);
		}
	}
}
