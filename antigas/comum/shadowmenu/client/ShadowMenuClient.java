package shadowmenu.client;

import net.minecraft.client.util.InputUtil;
import shadowmenu.base.Live;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ShadowMenuClient {
	public static final String MOD_ID = "shadowmenu";
	public static final Logger LOGGER = LoggerFactory.getLogger("Shadow Menu");

	static KeyBinding openMenu;
	static KeyBinding toggleCircle;

	static void start() {
		openMenu = Live.key("key.voidkeys.menu", InputUtil.GLFW_KEY_RIGHT_SHIFT);
		toggleCircle = Live.key("key.voidkeys.circle", InputUtil.GLFW_KEY_K);
		QuickUse.start();
	}

	static void tick(MinecraftClient client) {
		while (openMenu.wasPressed()) {
			client.setScreen(new ShadowMenuScreen(null));
		}

		while (toggleCircle.wasPressed()) {
			toggleCircle(client);
		}
	}

	private static void toggleCircle(MinecraftClient client) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		config.reachCircle = !config.reachCircle;
		config.save();

		if (client.player != null) {
			client.player.sendMessage(Text.translatable(config.reachCircle ? "shadowmenu.state.on" : "shadowmenu.state.off", Text.translatable("shadowmenu.option.circle")), true);
		}
	}

	static String version() {
		return Live.version();
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
