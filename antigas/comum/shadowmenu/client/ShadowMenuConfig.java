package shadowmenu.client;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import net.fabricmc.loader.api.FabricLoader;

/** Opções guardadas em config/shadowmenu.json. */
public final class ShadowMenuConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("shadowmenu.json");
	/** Opções de quando o mod se chamava VoidKeys. */
	private static final Path OLD_FILE = FabricLoader.getInstance().getConfigDir().resolve("voidkeys.json");
	private static ShadowMenuConfig instance;

	public boolean enabled = true;

	public HudModule.Settings keys = new HudModule.Settings(-24.0f, 1.0f);
	public HudModule.Settings tps = new HudModule.Settings(30.0f, 1.0f);
	public HudModule.Settings fps = new HudModule.Settings(46.0f, 1.0f);
	public HudModule.Settings ping = new HudModule.Settings(62.0f, 1.0f);
	public HudModule.Settings alerts = HudModule.Settings.rightSide();
	public HudModule.Settings armorHud = HudModule.Settings.bottomRight();

	/** Partes do bloco das teclas. */
	public boolean showMouse = true;
	public boolean showCps = true;
	public boolean showShift = true;
	public boolean showCtrl = true;

	/** Círculo de alcance: desligado de origem. */
	public boolean reachCircle = false;
	public boolean reachCircleSelf = true;

	/** Aviso no lugar das partículas de invisibilidade. */
	public boolean invisibleWarning = true;

	/** Vida dos rivais por cima do nome. */
	public boolean healthIndicator = true;

	public boolean smallFire = false;
	/** Tudo o que se tem na mão; inclui o escudo e o totem. */
	public boolean smallItems = false;
	public boolean smallShield = false;
	public boolean smallTotem = false;
	public boolean armorDurability = false;
	public boolean appleCount = false;

	/** Teclas de uso rápido: desligadas de origem, porque há servidores que as proíbem. */
	public boolean quickUse = false;

	public boolean saturation = true;
	/** Pontos em vez do nível por cima da barra de XP. */
	public boolean xpPoints = false;

	/** Vídeo ao abrir o jogo. */
	public boolean intro = true;

	/** Menu inicial próprio e o servidor a que o botão volta. */
	public boolean homeMenu = true;
	public String lastServerName;
	public String lastServerAddress;

	/** Mostrar o mod no perfil do Discord; o número só é preciso para usar outra aplicação. */
	public boolean discord = true;
	public String discordApplication;

	public boolean fullBright = false;
	public boolean visibleOres = false;

	/** Tamanho do menu; 1 = o maior que cabe no ecrã. */
	public float menuSize = 1.0f;

	public ColorSetting hudColor = new ColorSetting();
	public ColorSetting hotbarColor = new ColorSetting();
	public ColorSetting xpColor = new ColorSetting();
	public ColorSetting healthColor = new ColorSetting();
	public ColorSetting foodColor = new ColorSetting();
	public FoodIcon foodIcon = FoodIcon.ORIGINAL;

	public float opacity = 0.5f;

	public static ShadowMenuConfig get() {
		if (instance == null) {
			instance = load();
		}

		return instance;
	}

	private static ShadowMenuConfig load() {
		Path file = Files.exists(FILE) ? FILE : OLD_FILE;

		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file)) {
				JsonObject json = GSON.fromJson(reader, JsonObject.class);
				ShadowMenuConfig config = GSON.fromJson(json, ShadowMenuConfig.class);

				if (config != null) {
					if (json.has("posX")) {
						config.upgradeFrom10(json);
					}

					config.clamp();
					return config;
				}
			} catch (Exception e) {
				ShadowMenuClient.LOGGER.warn("Could not read {}, using defaults", file, e);
			}
		}

		return new ShadowMenuConfig();
	}

	public void save() {
		this.clamp();

		try {
			Files.createDirectories(FILE.getParent());

			try (Writer writer = Files.newBufferedWriter(FILE)) {
				GSON.toJson(this, writer);
			}
		} catch (Exception e) {
			ShadowMenuClient.LOGGER.warn("Could not save {}", FILE, e);
		}
	}

	/** Aproveita as opções da versão 1.0, em que tudo era uma peça só. */
	private void upgradeFrom10(JsonObject old) {
		float scale = old.has("scale") ? Math.clamp(old.get("scale").getAsFloat(), HudModule.MIN_SCALE, HudModule.MAX_SCALE) : 1.0f;
		this.keys = new HudModule.Settings(-24.0f, scale);
		this.tps = new HudModule.Settings(30.0f, scale);
		this.fps = new HudModule.Settings(46.0f, scale);
		this.ping = new HudModule.Settings(62.0f, scale);
		this.keys.enabled = isOn(old, "showKeys");
		this.tps.enabled = isOn(old, "showTps");
		this.fps.enabled = isOn(old, "showFps");
		this.ping.enabled = isOn(old, "showPing");
		this.showShift = this.showCtrl = isOn(old, "showModifiers");
	}

	private static boolean isOn(JsonObject json, String key) {
		return !json.has(key) || json.get(key).getAsBoolean();
	}

	private void clamp() {
		if (this.keys == null) this.keys = new HudModule.Settings(-24.0f, 1.0f);
		if (this.tps == null) this.tps = new HudModule.Settings(30.0f, 1.0f);
		if (this.fps == null) this.fps = new HudModule.Settings(46.0f, 1.0f);
		if (this.ping == null) this.ping = new HudModule.Settings(62.0f, 1.0f);
		if (this.alerts == null) this.alerts = HudModule.Settings.rightSide();
		if (this.armorHud == null) this.armorHud = HudModule.Settings.bottomRight();
		this.armorHud.clamp();
		this.keys.clamp();
		this.alerts.clamp();
		this.tps.clamp();
		this.fps.clamp();
		this.ping.clamp();
		if (this.hudColor == null) this.hudColor = new ColorSetting();
		if (this.hotbarColor == null) this.hotbarColor = new ColorSetting();
		if (this.xpColor == null) this.xpColor = new ColorSetting();
		if (this.healthColor == null) this.healthColor = new ColorSetting();
		if (this.foodColor == null) this.foodColor = new ColorSetting();
		if (this.foodIcon == null) this.foodIcon = FoodIcon.ORIGINAL;
		this.healthColor.clamp();
		this.foodColor.clamp();
		this.hudColor.clamp();
		this.hotbarColor.clamp();
		this.xpColor.clamp();
		this.menuSize = Math.clamp(this.menuSize, ShadowMenuScreen.MIN_SIZE, 1.0f);
		this.opacity = Math.clamp(this.opacity, 0.0f, 1.0f);
	}
}
