package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

import shadowmenu.base.Live;

@Mixin(ClientPlayNetworkHandler.class)
abstract class ClientPlayNetworkHandlerMixin {
	@Inject(method = "onWorldTimeUpdate", at = @At("TAIL"))
	private void shadowmenu$measureTps(WorldTimeUpdateS2CPacket packet, CallbackInfo info) {
		Live.hooks().serverTime(this, packet.time());
	}

	@Inject(method = "onEntityDamage", at = @At("TAIL"))
	private void shadowmenu$checkReach(EntityDamageS2CPacket packet, CallbackInfo info) {
		Live.hooks().damage(packet);
	}
}
