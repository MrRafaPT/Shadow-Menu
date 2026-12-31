package shadowmenu.base;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModel;

/**
 * Contorno brilhante nos minérios, com as texturas do pack "Visible Ores". Só se vê nas faces que já estão à vista: não é raio-X,
 * um minério tapado por outros blocos continua escondido.
 */
public final class VisibleOres {
	private static final List<String> ORES = List.of("coal_ore", "copper_ore", "deepslate_coal_ore", "deepslate_copper_ore", "deepslate_diamond_ore", "deepslate_emerald_ore", "deepslate_gold_ore", "deepslate_iron_ore", "deepslate_lapis_ore", "deepslate_redstone_ore", "diamond_ore", "emerald_ore", "gold_ore", "iron_ore", "lapis_ore", "nether_gold_ore", "nether_quartz_ore", "redstone_ore", "gilded_blackstone", "ancient_debris", "raw_iron_block", "raw_copper_block", "raw_gold_block");
	private static final Map<String, ExtraModelKey<BlockStateModel>> KEYS = new HashMap<>();
	/** Lido pelas threads que montam o terreno. */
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
		}

		ModelLoadingPlugin.register(context -> {
			KEYS.forEach((ore, key) -> context.addModel(key, SimpleUnbakedExtraModel.blockStateModel(BaseMod.id("block/ore/" + ore))));
			context.modifyBlockModelAfterBake().register((model, bake) -> {
				String ore = oreOf(bake.state());
				return ore == null ? model : new OreModel(model, KEYS.get(ore));
			});
		});
	}

	/** Quando a opção muda, o terreno tem de ser montado outra vez. */
	public static void set(Minecraft client, boolean wanted) {
		if (wanted != active) {
			active = wanted;

			if (client.level != null) {
				client.levelRenderer.allChanged();
			}
		}
	}

	private static String oreOf(BlockState state) {
		var id = BuiltInRegistries.BLOCK.getKey(state.getBlock());

		if (!id.getNamespace().equals("minecraft")) {
			return null;
		}

		return KEYS.containsKey(id.getPath()) ? id.getPath() : null;
	}

	private static final class OreModel extends WrapperBlockStateModel {
		private final ExtraModelKey<BlockStateModel> key;

		OreModel(BlockStateModel wrapped, ExtraModelKey<BlockStateModel> key) {
			super(wrapped);
			this.key = key;
		}

		private BlockStateModel current() {
			BlockStateModel glowing = active ? ((FabricModelManager) Minecraft.getInstance().getModelManager()).getModel(this.key) : null;
			return glowing == null ? this.wrapped : glowing;
		}

		@Override
		public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
			this.current().collectParts(random, parts);
		}

		@Override
		public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
			((FabricBlockStateModel) this.current()).emitQuads(emitter, level, pos, state, random, cullTest);
		}

		@Override
		public int materialFlags() {
			return this.current().materialFlags();
		}

		@Override
		public boolean hasMaterialFlag(int flag) {
			return (this.materialFlags() & flag) != 0;
		}

		@Override
		public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
			BlockStateModel model = this.current();
			return model == this.wrapped ? super.materialFlags(level, pos, state, random) : model.materialFlags();
		}

		@Override
		public boolean hasMaterialFlag(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, int flag) {
			return (this.materialFlags(level, pos, state, random) & flag) != 0;
		}

		@Override
		public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
			return active ? null : super.createGeometryKey(level, pos, state, random);
		}
	}
}
