package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemDisplayContext;

import shadowmenu.base.Live;

@Mixin(HeldItemRenderer.class)
abstract class HeldItemRendererMixin {
	@Inject(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V", at = @At("HEAD"))
	private void shadowmenu$shrink(LivingEntity entity, ItemStack stack, ItemDisplayContext context, MatrixStack pose, OrderedRenderCommandQueue queue, int light, CallbackInfo info) {
		pose.push();
		Live.hooks().handItem(pose, stack, context.isFirstPerson());
	}

	@Inject(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V", at = @At("RETURN"))
	private void shadowmenu$restore(LivingEntity entity, ItemStack stack, ItemDisplayContext context, MatrixStack pose, OrderedRenderCommandQueue queue, int light, CallbackInfo info) {
		pose.pop();
	}
}
