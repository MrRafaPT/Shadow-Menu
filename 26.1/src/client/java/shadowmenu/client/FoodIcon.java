package shadowmenu.client;

import net.minecraft.resources.Identifier;

/** Ícones para a barra de comida. */
public enum FoodIcon {
	ORIGINAL, APPLE, GOLDEN_APPLE, STEAK, BREAD, CARROT;

	private static final int HUNGER_COLOR = 0xFF9DB04A;

	public String key() {
		return this.name().toLowerCase(java.util.Locale.ROOT);
	}

	public Identifier preview() {
		return this == ORIGINAL ? Identifier.withDefaultNamespace("hud/food_full") : ShadowMenuClient.id("hud/food/" + this.key() + "_full");
	}

	/** Sprite e cor a usar no lugar do original, ou null para o deixar como está. */
	public static Replacement replace(Identifier original) {
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled || config.foodIcon == ORIGINAL && !config.foodColor.custom) {
			return null;
		}

		String path = original.getPath();
		// O frango original é colorido; para o pintar usa-se um desenho cinzento parecido.
		String icon = "hud/food/" + (config.foodIcon == ORIGINAL ? "drumstick" : config.foodIcon.key());

		if (path.contains("empty")) {
			return new Replacement(ShadowMenuClient.id(icon + "_empty"), 0xFFFFFFFF);
		}

		String part = path.contains("half") ? "_half" : "_full";
		// Com o efeito de fome a barra continua esverdeada, para se notar.
		boolean hunger = path.contains("hunger");
		boolean tinted = hunger || config.foodColor.custom;
		return new Replacement(ShadowMenuClient.id(icon + part + (tinted ? "_gray" : "")), hunger ? HUNGER_COLOR : config.foodColor.color(0xFFFFFFFF));
	}

	public record Replacement(Identifier sprite, int color) {
	}
}
