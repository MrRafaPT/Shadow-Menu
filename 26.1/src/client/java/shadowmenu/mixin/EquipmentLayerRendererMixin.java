package shadowmenu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;

import shadowmenu.base.Live;

@Mixin(EquipmentLayerRenderer.class)
abstract class EquipmentLayerRendererMixin {
	private static final String RENDER_LAYERS = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V";

	@ModifyVariable(method = RENDER_LAYERS, at = @At("HEAD"), argsOnly = true)
	private ResourceKey<EquipmentAsset> shadowmenu$armorColor(ResourceKey<EquipmentAsset> asset, @Local(argsOnly = true) EquipmentClientInfo.LayerType layer, @Local(argsOnly = true) ItemStack stack) {
		return Live.hooks().armor(layer, asset, stack);
	}

	@WrapOperation(method = RENDER_LAYERS, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"))
	private Object shadowmenu$hideTrim(ItemStack stack, DataComponentType<?> type, Operation<Object> original, @Local(argsOnly = true) ResourceKey<EquipmentAsset> asset) {
		return Live.hooks().hidesTrim(asset) ? null : original.call(stack, type);
	}
}
