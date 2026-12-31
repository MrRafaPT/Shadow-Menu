package shadowmenu.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import shadowmenu.base.Live;
import shadowmenu.base.WarningParticle;

@Mixin(SpellParticle.class)
abstract class SpellParticleMixin extends SingleQuadParticle implements WarningParticle {
	@Unique
	private boolean shadowmenu$warning;

	private SpellParticleMixin(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
		super(level, x, y, z, sprite);
	}

	@Override
	public void shadowmenu$warn() {
		this.shadowmenu$warning = true;
		this.setSprite(Live.hooks().warningSprite());
		this.setColor(1.0f, 1.0f, 1.0f);
		this.setAlpha(1.0f);
		this.quadSize = 0.17f;
	}

	/** O efeito normal muda de desenho a cada instante; o aviso fica. */
	@WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/SpellParticle;setSpriteFromAge(Lnet/minecraft/client/particle/SpriteSet;)V"))
	private boolean shadowmenu$keepSprite(SpellParticle particle, SpriteSet sprites) {
		return !this.shadowmenu$warning;
	}
}
