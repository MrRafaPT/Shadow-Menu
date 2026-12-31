package shadowmenu.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.Sprite;
import net.minecraft.entity.effect.StatusEffects;

/** Troca as partículas da poção de invisibilidade, que o jogo já mostra, por um sinal de aviso. */
public final class InvisibleWarning {
	private InvisibleWarning() {
	}

	/** As partículas dos efeitos só se distinguem pela cor. */
	public static boolean applies(float red, float green, float blue) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		int color = Math.round(red * 255) << 16 | Math.round(green * 255) << 8 | Math.round(blue * 255);
		return config.enabled && config.invisibleWarning && color == (StatusEffects.field_5905.comp_349().getColor() & 0xFFFFFF);
	}

	public static Sprite sprite() {
		return ((SpriteAtlasTexture) MinecraftClient.getInstance().getTextureManager().getTexture(SpriteAtlasTexture.PARTICLE_ATLAS_TEXTURE)).getSprite(ShadowMenuClient.id("invisible"));
	}
}
