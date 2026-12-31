package shadowmenu.client;

/** Cada peça do HUD, com posição, tamanho e estado próprios. */
public enum HudModule {
	KEYS, TPS, FPS, PING, ALERTS, ARMOR;

	/**
	 * A posição guarda-se como distância à margem (ou ao centro) mais próxima,
	 * para as peças ficarem no sítio quando a janela muda de tamanho.
	 */
	public static final class Settings {
		public boolean enabled = true;
		public float anchorX = 0.0f;
		public float anchorY = 0.5f;
		public float offsetX = 4.0f;
		public float offsetY;
		public float scale = 1.0f;

		public Settings() {
		}

		Settings(float offsetY, float scale) {
			this.offsetY = offsetY * scale;
			this.scale = scale;
		}

		/** Os alertas começam na lateral direita, a meio do ecrã. */
		static Settings rightSide() {
			Settings settings = new Settings();
			settings.anchorX = 1.0f;
			settings.offsetX = -4.0f;
			return settings;
		}

		/** A armadura começa no canto inferior direito. */
		static Settings bottomRight() {
			Settings settings = rightSide();
			settings.anchorY = 1.0f;
			settings.offsetY = -4.0f;
			return settings;
		}

		void clamp() {
			this.scale = Math.clamp(this.scale, MIN_SCALE, MAX_SCALE);
			this.anchorX = Math.clamp(this.anchorX, 0.0f, 1.0f);
			this.anchorY = Math.clamp(this.anchorY, 0.0f, 1.0f);
		}
	}

	public static final float MIN_SCALE = 0.5f;
	public static final float MAX_SCALE = 2.5f;

	public Settings settings() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		return switch (this) {
		case KEYS -> config.keys;
		case TPS -> config.tps;
		case FPS -> config.fps;
		case PING -> config.ping;
		case ALERTS -> config.alerts;
		case ARMOR -> config.armorHud;
		};
	}

	float width() {
		return switch (this) {
		case ALERTS -> KeystrokesHud.ALERT_WIDTH;
		case ARMOR -> ArmorHud.WIDTH;
		case KEYS, TPS, FPS, PING -> KeystrokesHud.WIDTH;
		} * this.settings().scale;
	}

	float height() {
		return switch (this) {
		case KEYS -> KeystrokesHud.keysHeight(ShadowMenuConfig.get());
		case ALERTS -> KeystrokesHud.ALERT_HEIGHT;
		case ARMOR -> ArmorHud.height();
		case TPS, FPS, PING -> KeystrokesHud.STAT_ROW;
		} * this.settings().scale;
	}

	float left(int getScaledWindowWidth) {
		return position(this.settings().anchorX, this.settings().offsetX, getScaledWindowWidth - this.width());
	}

	float top(int getScaledWindowHeight) {
		return position(this.settings().anchorY, this.settings().offsetY, getScaledWindowHeight - this.height());
	}

	private static float position(float anchor, float offset, float space) {
		return Math.clamp(anchor * space + offset, 0.0f, Math.max(0.0f, space));
	}

	void moveTo(float left, float top, int getScaledWindowWidth, int getScaledWindowHeight) {
		Settings settings = this.settings();
		float spaceX = getScaledWindowWidth - this.width();
		float spaceY = getScaledWindowHeight - this.height();
		left = Math.clamp(left, 0.0f, Math.max(0.0f, spaceX));
		top = Math.clamp(top, 0.0f, Math.max(0.0f, spaceY));
		settings.anchorX = nearestAnchor(left + this.width() / 2.0f, getScaledWindowWidth);
		settings.anchorY = nearestAnchor(top + this.height() / 2.0f, getScaledWindowHeight);
		settings.offsetX = left - settings.anchorX * spaceX;
		settings.offsetY = top - settings.anchorY * spaceY;
	}

	private static float nearestAnchor(float center, int size) {
		return center < size / 3.0f ? 0.0f : center > size * 2.0f / 3.0f ? 1.0f : 0.5f;
	}

	boolean contains(double x, double y, int getScaledWindowWidth, int getScaledWindowHeight) {
		float left = this.left(getScaledWindowWidth);
		float top = this.top(getScaledWindowHeight);
		return x >= left && y >= top && x < left + this.width() && y < top + this.height();
	}
}
