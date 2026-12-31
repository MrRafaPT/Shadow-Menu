package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;

import shadowmenu.base.Live;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
	@Inject(method = "handleSetTime", at = @At("TAIL"))
	private void shadowmenu$measureTps(ClientboundSetTimePacket packet, CallbackInfo info) {
		Live.hooks().serverTime(this, packet.gameTime());
	}

	@Inject(method = "handleDamageEvent", at = @At("TAIL"))
	private void shadowmenu$checkReach(ClientboundDamageEventPacket packet, CallbackInfo info) {
		Live.hooks().damage(packet);
	}
}
