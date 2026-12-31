package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.EntityEffectParticleEffect;

import shadowmenu.base.Live;
import shadowmenu.base.WarningParticle;

@Mixin(SpellParticle.EntityFactory.class)
abstract class EntityEffectFactoryMixin {
	@Inject(method = "method_3098(Lnet/minecraft/particle/EntityEffectParticleEffect;Lnet/minecraft/client/world/ClientWorld;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("RETURN"))
	private void shadowmenu$warn(EntityEffectParticleEffect option, ClientWorld world, double x, double y, double z, double xd, double yd, double zd, CallbackInfoReturnable<Particle> info) {
		if (info.getReturnValue() instanceof WarningParticle particle && Live.hooks().warns(option.getRed(), option.getGreen(), option.getBlue())) {
			particle.shadowmenu$warn();
		}
	}
}
