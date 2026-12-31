package shadowmenu.client.compat;

import java.util.function.UnaryOperator;

import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;

import shadowmenu.mixin.NativeImageAccessor;

/** As restantes diferenças entre versões do jogo. */
public final class Compat {
	private Compat() {
	}

	public static boolean matches(KeyBinding binding, int key, int scancode) {
		return binding.matchesKey(key, scancode);
	}

	public static String name(KeyBinding binding) {
		return binding.getTranslationKey();
	}

	public static boolean isKeyDown(MinecraftClient client, int key) {
		return InputUtil.isKeyPressed(client.getWindow().getHandle(), key);
	}

	public static String gameVersion() {
		return SharedConstants.getGameVersion().getName();
	}

	public static RenderLayer debugQuads() {
		return RenderLayer.getDebugQuads();
	}

	public static float tickProgress(RenderTickCounter counter, boolean ticking) {
		return counter.getTickDelta(ticking);
	}

	/** Alcance permitido; nesta versão não depende da arma. */
	public static double reach(PlayerEntity player) {
		return player.getEntityInteractionRange();
	}

	/** Ainda não há lanças nesta versão. */
	public static boolean isSpear(RegistryEntry<DamageType> type) {
		return false;
	}

	public static UnaryOperator<Style> font(Identifier font) {
		return style -> style.withFont(font);
	}

	public static NativeImage image(int width, int height, long pixels) {
		return NativeImageAccessor.shadowmenu$create(NativeImage.Format.RGBA, width, height, true, pixels);
	}

	public static NativeImageBackedTexture smoothTexture(NativeImage image) {
		NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
		texture.setFilter(true, false);
		return texture;
	}

	public static SoundInstance uiSound(SoundEvent sound) {
		return PositionedSoundInstance.master(sound, 1.0f, 1.0f);
	}

	public static int selectedSlot(PlayerEntity player) {
		return player.getInventory().selectedSlot;
	}

	public static InputUtil.Key key(int key, int scancode) {
		return InputUtil.fromKeyCode(key, scancode);
	}
}
