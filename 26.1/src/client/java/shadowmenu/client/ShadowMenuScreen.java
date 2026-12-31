package shadowmenu.client;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import net.minecraft.util.Util;

import shadowmenu.base.Live;
import shadowmenu.client.ui.Ui;
import shadowmenu.client.ui.Widgets;

/** Menu do ShadowMenu, com visual próprio. */
public final class ShadowMenuScreen extends Screen {
	private static final int WIDTH = 372;
	private static final int HEIGHT = 230;
	private static final int SIDEBAR = 92;
	private static final int CONTENT_X = SIDEBAR + 14;
	private static final int CONTENT_WIDTH = WIDTH - CONTENT_X - 14;
	private static final int CONTENT_Y = 40;
	private static final int ROW = 28;
	private static final int HUD_ROW = 24;
	private static final int VIEW_ROW = 21;
	static final float MIN_SIZE = 0.4f;
	private static final float SIZE_STEP = 0.15f;

	private enum Section {
		HUD, KEYS, PVP, ITEMS, VIEW, WORLD, COLORS, HOME, GENERAL;

		String key() {
			return "shadowmenu.section." + this.name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	private enum Target {
		HUD(0xFFFFFFFF), HOTBAR(0xFF8B8B8B), XP(0xFF80FF20), HEALTH(0xFFFF1313), FOOD(0xFFB5743C);

		/** Cor de amostra quando está a original. */
		private final int original;

		Target(int original) {
			this.original = original;
		}

		ColorSetting setting() {
			ShadowMenuConfig config = ShadowMenuConfig.get();
			return switch (this) {
			case HUD -> config.hudColor;
			case HOTBAR -> config.hotbarColor;
			case XP -> config.xpColor;
			case HEALTH -> config.healthColor;
			case FOOD -> config.foodColor;
			};
		}
	}

	/** Matiz, saturação e brilho das cores prontas. */
	private static final float[][] PRESETS = {{0.72f, 0.65f, 1}, {0.6f, 0.75f, 1}, {0.52f, 0.75f, 1}, {0.38f, 0.7f, 0.9f}, {0.27f, 0.75f, 1},
			{0.15f, 0.75f, 1}, {0.08f, 0.85f, 1}, {0.0f, 0.75f, 1}, {0.9f, 0.55f, 1}, {0, 0, 1}};

	private static Section section = Section.HUD;
	private static Target target = Target.HUD;
	private final Screen parent;
	/** Atalho à espera de uma tecla nova. */
	private KeyMapping listening;
	private Ui.Frame frame = new Ui.Frame(0, 0, 1);

	public ShadowMenuScreen(Screen parent) {
		super(Component.translatable("shadowmenu.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.frame = Ui.frame(WIDTH, HEIGHT, WIDTH + 12, HEIGHT + 6, -1, ShadowMenuConfig.get().menuSize);
		int y = 40;

		for (Section entry : Section.values()) {
			this.addRenderableWidget(new Widgets.Tab(12, y, SIDEBAR - 20, 18, I18n.get(entry.key()), () -> section == entry, () -> this.open(entry)));
			y += 20;
		}

		this.addRenderableWidget(new Widgets.Action(WIDTH - 30, 12, 18, 18, "×", false, this::onClose));

		switch (section) {
		case HUD -> this.hudSection();
		case KEYS -> this.keysSection();
		case PVP -> this.pvpSection();
		case ITEMS -> this.itemsSection();
		case VIEW -> this.viewSection();
		case WORLD -> this.worldSection();
		case COLORS -> this.colorsSection();
		case HOME -> this.homeSection();
		case GENERAL -> this.generalSection();
		}
	}

	private void open(Section entry) {
		this.listening = null;

		if (section != entry) {
			section = entry;
			this.rebuildWidgets();
		}
	}

	private void hudSection() {
		int y = CONTENT_Y;
		String[] keys = {"keys", "tps", "fps", "ping", "alerts", "armor_hud"};

		for (HudModule module : HudModule.values()) {
			HudModule.Settings settings = module.settings();
			String label = option(keys[module.ordinal()]);
			// A barra fica primeiro para receber o clique antes do cartão que está por baixo.
			Widgets.Slider slider = this.addWidget(new Widgets.Slider(CONTENT_X + 96, y, 118, HUD_ROW - 1, label + " - " + I18n.get("shadowmenu.option.size"),
					HudModule.MIN_SCALE, HudModule.MAX_SCALE, () -> settings.scale, value -> settings.scale = (float) value));
			this.addRenderableWidget(new Widgets.Toggle(CONTENT_X, y, CONTENT_WIDTH, HUD_ROW - 1, label, null, 86, () -> settings.enabled, value -> settings.enabled = value));
			this.addRenderableOnly(slider);
			y += HUD_ROW;
		}

		this.addRenderableWidget(new Widgets.Action(CONTENT_X, y + 5, CONTENT_WIDTH, 21, option("move"), false, () -> this.minecraft.setScreen(new MoveHudScreen(this))));
	}

	private void keysSection() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		this.toggle(0, "mouse", () -> config.showMouse, value -> config.showMouse = value);
		this.toggle(1, "cps", () -> config.showCps, value -> config.showCps = value);
		this.toggle(2, "shift", () -> config.showShift, value -> config.showShift = value);
		this.toggle(3, "ctrl", () -> config.showCtrl, value -> config.showCtrl = value);
	}

	private void pvpSection() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		this.toggle(0, "alerts", () -> config.alerts.enabled, value -> config.alerts.enabled = value);
		this.toggle(1, "circle", () -> config.reachCircle, value -> config.reachCircle = value);
		this.toggle(2, "circle_self", () -> config.reachCircleSelf, value -> config.reachCircleSelf = value);
		this.toggle(3, "health", () -> config.healthIndicator, value -> config.healthIndicator = value);
		this.toggle(4, "invisible", () -> config.invisibleWarning, value -> config.invisibleWarning = value);
	}

	private void itemsSection() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		this.toggle(0, "quick", () -> config.quickUse, value -> config.quickUse = value);
		int row = 1;

		for (QuickUse.Item item : QuickUse.Item.values()) {
			this.addRenderableWidget(new Widgets.KeyButton(CONTENT_X, CONTENT_Y + row * ROW, CONTENT_WIDTH, ROW - 1, I18n.get(item.key()),
					() -> this.listening == item.mapping ? I18n.get("shadowmenu.key.press") : keyName(item.mapping), () -> this.listening == item.mapping, () -> this.listening = item.mapping));
			row++;
		}
	}

	private void viewSection() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		this.toggle(0, VIEW_ROW, "fire", () -> config.smallFire, value -> config.smallFire = value);
		this.toggle(1, VIEW_ROW, "small_items", () -> config.smallItems, value -> config.smallItems = value);
		this.toggle(2, VIEW_ROW, "shield", () -> config.smallShield, value -> config.smallShield = value);
		this.toggle(3, VIEW_ROW, "totem", () -> config.smallTotem, value -> config.smallTotem = value);
		this.toggle(4, VIEW_ROW, "armor", () -> config.armorDurability, value -> config.armorDurability = value);
		this.toggle(5, VIEW_ROW, "apples", () -> config.appleCount, value -> config.appleCount = value);
		this.toggle(6, VIEW_ROW, "saturation", () -> config.saturation, value -> config.saturation = value);
		this.toggle(7, VIEW_ROW, "xp_points", () -> config.xpPoints, value -> config.xpPoints = value);
	}

	private void worldSection() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		this.toggle(0, "bright", () -> config.fullBright, value -> config.fullBright = value);

		// A versão pública não traz as texturas do pack.
		if (ShadowMenuScreen.class.getResource("/assets/shadowmenu/models/block/ore/diamond_ore.json") != null) {
			this.toggle(1, "ores", () -> config.visibleOres, value -> config.visibleOres = value);
		}
	}

	private void homeSection() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		this.toggle(0, "home", () -> config.homeMenu, value -> config.homeMenu = value);
		this.toggle(1, "intro", () -> config.intro, value -> config.intro = value);
		this.toggle(2, "discord", () -> config.discord, value -> config.discord = value);
	}

	private void colorsSection() {
		int gap = 5;
		int tabWidth = (CONTENT_WIDTH - gap * 4) / 5;

		for (Target entry : Target.values()) {
			this.addRenderableWidget(new Widgets.ColorTab(CONTENT_X + entry.ordinal() * (tabWidth + gap), CONTENT_Y, tabWidth, 30,
					I18n.get("shadowmenu.color." + entry.name().toLowerCase(java.util.Locale.ROOT)), () -> target == entry, () -> entry.setting().color(entry.original), () -> this.edit(entry)));
		}

		for (int i = 0; i < PRESETS.length; i++) {
			float[] preset = PRESETS[i];
			this.addRenderableWidget(new Widgets.Swatch(CONTENT_X + 4 + i * 25, CONTENT_Y + 42, 18, I18n.get("shadowmenu.color.preset") + " " + (i + 1),
					0xFF000000 | Mth.hsvToRgb(preset[0], preset[1], preset[2]), () -> target.setting().set(preset[0], preset[1], preset[2])));
		}

		int x = CONTENT_X + 66;
		int width = CONTENT_WIDTH - 72;
		this.addRenderableWidget(new Widgets.GradientSlider(x, CONTENT_Y + 68, width, 18, I18n.get("shadowmenu.color.hue"), () -> target.setting().hue,
				value -> this.pick((float) value, -1, -1), value -> 0xFF000000 | Mth.hsvToRgb((float) Math.min(value, 0.9999), 1, 1)));
		this.addRenderableWidget(new Widgets.GradientSlider(x, CONTENT_Y + 90, width, 18, I18n.get("shadowmenu.color.saturation"), () -> target.setting().saturation,
				value -> this.pick(-1, (float) value, -1), value -> 0xFF000000 | Mth.hsvToRgb(Math.min(target.setting().hue, 0.9999f), (float) value, target.setting().brightness)));
		this.addRenderableWidget(new Widgets.GradientSlider(x, CONTENT_Y + 112, width, 18, I18n.get("shadowmenu.color.brightness"), () -> target.setting().brightness,
				value -> this.pick(-1, -1, (float) value), value -> 0xFF000000 | Mth.hsvToRgb(Math.min(target.setting().hue, 0.9999f), target.setting().saturation, (float) value)));
		int resetX = CONTENT_X;

		if (target == Target.FOOD) {
			ShadowMenuConfig config = ShadowMenuConfig.get();

			for (FoodIcon icon : FoodIcon.values()) {
				this.addRenderableWidget(new Widgets.IconButton(resetX + 1, CONTENT_Y + 149, 24, I18n.get("shadowmenu.food." + icon.key()), icon.preview(), () -> config.foodIcon == icon, () -> config.foodIcon = icon));
				resetX += 29;
			}
		}

		this.addRenderableWidget(new Widgets.Action(resetX, CONTENT_Y + 149, CONTENT_X + CONTENT_WIDTH - resetX, 24, I18n.get("shadowmenu.color.reset"), false, () -> target.setting().custom = false));
	}

	private void edit(Target entry) {
		if (target != entry) {
			target = entry;
			this.rebuildWidgets();
		}
	}

	/** Muda só o que não for negativo. */
	private void pick(float hue, float saturation, float brightness) {
		ColorSetting setting = target.setting();
		setting.set(hue < 0 ? setting.hue : hue, saturation < 0 ? setting.saturation : saturation, brightness < 0 ? setting.brightness : brightness);
	}

	private void extractColors(GuiGraphicsExtractor graphics) {
		graphics.fill(CONTENT_X + 4, CONTENT_Y + 34, CONTENT_X + CONTENT_WIDTH - 4, CONTENT_Y + 35, Ui.LINE);
		String[] keys = {"hue", "saturation", "brightness"};

		for (int i = 0; i < keys.length; i++) {
			Ui.fit(graphics, Ui.Type.SMALL, I18n.get("shadowmenu.color." + keys[i]), CONTENT_X + 6, CONTENT_Y + 73 + i * 22, 56, Ui.MUTED);
		}
	}

	private void generalSection() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		this.toggle(0, "enabled", () -> config.enabled, value -> config.enabled = value);
		this.addRenderableWidget(new Widgets.Slider(CONTENT_X + 108, CONTENT_Y + ROW, CONTENT_WIDTH - 116, ROW - 1, option("opacity"), 0, 1, () -> config.opacity, value -> config.opacity = (float) value));
		int y = CONTENT_Y + ROW * 2 + 4;
		int right = CONTENT_X + CONTENT_WIDTH - 6;
		this.addRenderableWidget(new Widgets.Action(right - 74, y, 20, 19, "-", false, () -> this.resize(-SIZE_STEP)));
		this.addRenderableWidget(new Widgets.Action(right - 20, y, 20, 19, "+", false, () -> this.resize(SIZE_STEP)));
		this.addRenderableWidget(new Widgets.Action(CONTENT_X, CONTENT_Y + ROW * 5 + 4, CONTENT_WIDTH, 21, option("update") + "  ·  " + Live.version(), false, () -> Util.getPlatform().openPath(Live.FOLDER)));
	}

	private void resize(float change) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		config.menuSize = Math.clamp(config.menuSize + change, MIN_SIZE, 1.0f);
	}

	private void toggle(int row, String key, BooleanSupplier getter, Consumer<Boolean> setter) {
		this.toggle(row, ROW, key, getter, setter);
	}

	private void toggle(int row, int rowHeight, String key, BooleanSupplier getter, Consumer<Boolean> setter) {
		this.addRenderableWidget(new Widgets.Toggle(CONTENT_X, CONTENT_Y + row * rowHeight, CONTENT_WIDTH, rowHeight - 1, option(key), I18n.get("shadowmenu.option." + key + ".description"), CONTENT_WIDTH - 50, getter, setter));
	}

	private static String option(String key) {
		return I18n.get("shadowmenu.option." + key);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		if (this.parent instanceof HomeScreen) {
			HomeScreen.paint(this.minecraft, graphics, this.width, this.height);
			graphics.fill(0, 0, this.width, this.height, 0x70000000);
		} else if (this.minecraft.level == null) {
			super.extractBackground(graphics, mouseX, mouseY, partialTick);
		} else {
			graphics.fill(0, 0, this.width, this.height, 0x70000000);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		this.frame = Ui.frame(WIDTH, HEIGHT, WIDTH + 12, HEIGHT + 6, -1, ShadowMenuConfig.get().menuSize);
		this.frame.push(graphics);
		Ui.round(graphics, 0, 0, WIDTH, HEIGHT, 10, Ui.PANEL);
		graphics.fill(SIDEBAR, 14, SIDEBAR + 1, HEIGHT - 14, Ui.LINE);
		Ui.text(graphics, Ui.Type.BOLD, "Shadow Menu", 12, 16, Ui.TEXT);
		Ui.text(graphics, Ui.Type.TITLE, I18n.get(section.key()), CONTENT_X + 8, 15, Ui.TEXT);

		if (section == Section.COLORS) {
			this.extractColors(graphics);
		} else if (section == Section.GENERAL) {
			this.extractGeneral(graphics);
		}

		super.extractRenderState(graphics, (int) Math.floor(this.frame.localX(mouseX)), (int) Math.floor(this.frame.localY(mouseY)), partialTick);
		this.extractHint(graphics);
		graphics.pose().popMatrix();
	}

	/** Rodapé: explica a opção apontada. */
	private void extractHint(GuiGraphicsExtractor graphics) {
		String hint = section == Section.GENERAL ? I18n.get("shadowmenu.shortcuts.hint") : section == Section.ITEMS ? I18n.get("shadowmenu.quick.hint") : null;

		for (var widget : this.children()) {
			if (widget instanceof Widgets.Toggle toggle && toggle.hint() != null) {
				hint = toggle.hint();
			}
		}

		if (hint != null) {
			Ui.fit(graphics, Ui.Type.SMALL, hint, CONTENT_X + 8, HEIGHT - 17, CONTENT_WIDTH - 12, Ui.MUTED);
		}
	}

	private void extractGeneral(GuiGraphicsExtractor graphics) {
		int y = CONTENT_Y + ROW;
		label(graphics, y, option("opacity"));
		label(graphics, y + ROW, option("menu_size"));
		Ui.centered(graphics, Ui.Type.SMALL, Math.round(ShadowMenuConfig.get().menuSize * 100) + "%", CONTENT_X + CONTENT_WIDTH - 43, y + ROW + 10, Ui.TEXT);
		label(graphics, y + ROW * 2, I18n.get(ShadowMenuClient.openMenu.getName()));
		shortcut(graphics, y + ROW * 2 + 7, ShadowMenuClient.openMenu);
		label(graphics, y + ROW * 3, I18n.get(ShadowMenuClient.toggleCircle.getName()));
		shortcut(graphics, y + ROW * 3 + 7, ShadowMenuClient.toggleCircle);
	}

	private static void label(GuiGraphicsExtractor graphics, int y, String text) {
		Widgets.row(graphics, CONTENT_X, y, CONTENT_WIDTH, ROW - 1, 0);
		Ui.fit(graphics, Ui.Type.BODY, text, CONTENT_X + 8, y + ROW / 2 - 4, CONTENT_WIDTH - 90, Ui.TEXT);
	}

	private static String keyName(KeyMapping mapping) {
		if (mapping.isUnbound()) {
			return I18n.get("shadowmenu.key.unknown");
		}

		// Os nomes das teclas do jogo vêm no idioma do jogo; os mais comuns traduzem-se aqui.
		String translation = "shadowmenu.key." + mapping.saveString().replace("key.keyboard.", "").replace("key.mouse.", "mouse.").replace('.', '_');
		return I18n.exists(translation) ? I18n.get(translation) : mapping.getTranslatedKeyMessage().getString();
	}

	private static void shortcut(GuiGraphicsExtractor graphics, int y, KeyMapping mapping) {
		String key = keyName(mapping);
		int width = Ui.width(Ui.Type.SMALL, key) + 10;
		int right = CONTENT_X + CONTENT_WIDTH - 8;
		Ui.round(graphics, right - width, y, width, 13, 4, Ui.CARD_HOVER);
		Ui.text(graphics, Ui.Type.SMALL, key, right - width + 5, y + 2, Ui.TEXT);
	}

	private MouseButtonEvent local(MouseButtonEvent event) {
		return new MouseButtonEvent(this.frame.localX(event.x()), this.frame.localY(event.y()), event.buttonInfo());
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (this.listening != null) {
			this.bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
			return true;
		}

		return super.mouseClicked(this.local(event), doubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		return super.mouseReleased(this.local(event));
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
		return super.mouseDragged(this.local(event), deltaX / this.frame.scale(), deltaY / this.frame.scale());
	}

	private void bind(InputConstants.Key key) {
		this.listening.setKey(key);
		KeyMapping.resetMapping();
		this.minecraft.options.save();
		this.listening = null;
	}

	/** A tecla que abre o menu também o fecha. */
	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.listening != null) {
			this.bind(event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event));
			return true;
		}

		if (ShadowMenuClient.openMenu.matches(event)) {
			this.onClose();
			return true;
		}

		return super.keyPressed(event);
	}

	@Override
	public void removed() {
		ShadowMenuConfig.get().save();
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(this.parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
