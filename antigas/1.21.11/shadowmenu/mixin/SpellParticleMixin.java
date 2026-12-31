package shadowmenu.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.world.ClientWorld;

import shadowmenu.base.Live;
import shadowmenu.base.WarningParticle;

@Mixin(SpellParticle.class)
abstract class SpellParticleMixin extends BillboardParticle implements WarningParticle {
	@Unique
	private boolean shadowmenu$warning;

	private SpellParticleMixin(ClientWorld world, double x, double y, double z, Sprite sprite) {
		super(world, x, y, z, sprite);
	}

	@Override
	public void shadowmenu$warn() {
		this.shadowmenu$warning = true;
		this.setSprite(Live.hooks().warningSprite());
		this.setColor(1.0f, 1.0f, 1.0f);
		this.setAlpha(1.0f);
		this.scale = 0.17f;
	}

	/** O efeito normal muda de desenho a cada instante; o aviso fica. */
	@WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/SpellParticle;updateSprite(Lnet/minecraft/client/particle/SpriteProvider;)V"))
	private boolean shadowmenu$keepSprite(SpellParticle particle, SpriteProvider sprites) {
		return !this.shadowmenu$warning;
	}
}
