package shadowmenu.client.compat;

import java.util.function.UnaryOperator;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;

import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.type.AttackRangeComponent;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.util.Identifier;

/** As restantes diferenças entre versões do jogo. */
public final class Compat {
	private Compat() {
	}

	public static boolean matches(KeyBinding binding, int key, int scancode) {
		return binding.matchesKey(new KeyInput(key, scancode, 0));
	}

	public static String name(KeyBinding binding) {
		return binding.getId();
	}

	public static boolean isKeyDown(MinecraftClient client, int key) {
		return InputUtil.isKeyPressed(client.getWindow(), key);
	}

	public static String gameVersion() {
		return SharedConstants.getGameVersion().comp_4025();
	}

	public static RenderLayer debugQuads() {
		return RenderLayers.debugQuads();
	}

	public static float tickProgress(RenderTickCounter counter, boolean ticking) {
		return counter.getTickProgress(ticking);
	}

	/** Alcance permitido com o que o jogador tem na mão. */
	public static double reach(PlayerEntity player) {
		AttackRangeComponent range = player.getAttackRange();
		return range == null ? player.getEntityInteractionRange() : Math.max(range.getEffectiveMaxRange(player) + range.comp_5262(), player.getEntityInteractionRange());
	}

	public static boolean isSpear(RegistryEntry<DamageType> type) {
		return type.matchesKey(DamageTypes.SPEAR);
	}

	public static UnaryOperator<Style> font(Identifier font) {
		StyleSpriteSource source = new StyleSpriteSource.Font(font);
		return style -> style.withFont(source);
	}

	public static NativeImage image(int width, int height, long pixels) {
		return new NativeImage(NativeImage.Format.RGBA, width, height, true, pixels);
	}

	public static NativeImageBackedTexture smoothTexture(NativeImage image) {
		return new SmoothTexture(image);
	}

	public static SoundInstance uiSound(SoundEvent sound) {
		return PositionedSoundInstance.ui(sound, 1.0f, 1.0f);
	}

	public static int selectedSlot(PlayerEntity player) {
		return player.getInventory().getSelectedSlot();
	}

	public static InputUtil.Key key(int key, int scancode) {
		return InputUtil.fromKeyCode(new KeyInput(key, scancode, 0));
	}

	private static final class SmoothTexture extends NativeImageBackedTexture {
		SmoothTexture(NativeImage image) {
			super(() -> "Shadow Menu intro", image);
			this.sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
		}
	}
}
