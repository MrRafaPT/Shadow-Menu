package shadowmenu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.effect.MobEffects;

/** Troca as partículas da poção de invisibilidade, que o jogo já mostra, por um sinal de aviso. */
public final class InvisibleWarning {
	private InvisibleWarning() {
	}

	/** As partículas dos efeitos só se distinguem pela cor. */
	public static boolean applies(float red, float green, float blue) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		int color = Math.round(red * 255) << 16 | Math.round(green * 255) << 8 | Math.round(blue * 255);
		return config.enabled && config.invisibleWarning && color == (MobEffects.INVISIBILITY.value().getColor() & 0xFFFFFF);
	}

	public static TextureAtlasSprite sprite() {
		return ((TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES)).getSprite(ShadowMenuClient.id("invisible"));
	}
}
