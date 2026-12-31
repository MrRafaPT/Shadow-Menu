package shadowmenu.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import shadowmenu.base.Live;

@Mixin(ItemModelResolver.class)
abstract class ItemModelResolverMixin {
	@WrapOperation(method = "appendItemLayers", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"))
	private Object shadowmenu$itemIcon(ItemStack stack, DataComponentType<?> type, Operation<Object> original) {
		Object model = original.call(stack, type);
		return model instanceof Identifier id ? Live.hooks().itemModel(id, stack) : model;
	}
}
