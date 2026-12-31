package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.util.RandomSource;

import shadowmenu.base.Live;
import shadowmenu.base.WarningParticle;

@Mixin(SpellParticle.MobEffectProvider.class)
abstract class MobEffectProviderMixin {
	@Inject(method = "createParticle(Lnet/minecraft/core/particles/ColorParticleOption;Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/util/RandomSource;)Lnet/minecraft/client/particle/Particle;", at = @At("RETURN"))
	private void shadowmenu$warn(ColorParticleOption option, ClientLevel level, double x, double y, double z, double xd, double yd, double zd, RandomSource random, CallbackInfoReturnable<Particle> info) {
		if (info.getReturnValue() instanceof WarningParticle particle && Live.hooks().warns(option.getRed(), option.getGreen(), option.getBlue())) {
			particle.shadowmenu$warn();
		}
	}
}
