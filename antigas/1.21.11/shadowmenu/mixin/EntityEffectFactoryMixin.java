package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.TintedParticleEffect;
import net.minecraft.util.math.random.Random;

import shadowmenu.base.Live;
import shadowmenu.base.WarningParticle;

@Mixin(SpellParticle.EntityFactory.class)
abstract class EntityEffectFactoryMixin {
	@Inject(method = "method_3098(Lnet/minecraft/particle/TintedParticleEffect;Lnet/minecraft/client/world/ClientWorld;DDDDDDLnet/minecraft/util/math/random/Random;)Lnet/minecraft/client/particle/Particle;", at = @At("RETURN"))
	private void shadowmenu$warn(TintedParticleEffect option, ClientWorld world, double x, double y, double z, double xd, double yd, double zd, Random random, CallbackInfoReturnable<Particle> info) {
		if (info.getReturnValue() instanceof WarningParticle particle && Live.hooks().warns(option.getRed(), option.getGreen(), option.getBlue())) {
			particle.shadowmenu$warn();
		}
	}
}
