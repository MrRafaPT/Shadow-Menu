package shadowmenu.client;

import java.util.Locale;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.text.MutableText;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

/** Vida dos outros players por cima do nome. Só aparece quando o nome também se vê. */
public final class HealthIndicator {
	private HealthIndicator() {
	}

	public static Text text(LivingEntity entity) {
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled || !config.healthIndicator || !(entity instanceof PlayerEntity) || entity == MinecraftClient.getInstance().player) {
			return null;
		}

		float health = entity.getHealth();
		float fraction = health / Math.max(1.0f, entity.getMaxHealth());
		int color = fraction > 0.6f ? 0x55FF55 : fraction > 0.3f ? 0xFFFF55 : 0xFF5555;
		MutableText text = Text.literal(number(health) + " ").withColor(color).append(Text.literal("❤").withColor(0xFF5555));

		if (entity.getAbsorptionAmount() > 0) {
			text.append(Text.literal(" +" + number(entity.getAbsorptionAmount())).withColor(0xFFC83D));
		}

		return text;
	}

	private static String number(float value) {
		float rounded = Math.round(value * 10) / 10.0f;
		return rounded == (int) rounded ? Integer.toString((int) rounded) : String.format(Locale.ROOT, "%.1f", rounded);
	}
}
