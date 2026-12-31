package shadowmenu.client;

import com.mojang.blaze3d.platform.InputConstants;
import shadowmenu.base.Live;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class ShadowMenuClient {
	public static final String MOD_ID = "shadowmenu";
	public static final Logger LOGGER = LoggerFactory.getLogger("Shadow Menu");

	static KeyMapping openMenu;
	static KeyMapping toggleCircle;

	static void start() {
		openMenu = Live.key("key.voidkeys.menu", InputConstants.KEY_RSHIFT, null);
		toggleCircle = Live.key("key.voidkeys.circle", InputConstants.KEY_K, null);
		QuickUse.start(openMenu.getCategory());
	}

	static void tick(Minecraft client) {
		while (openMenu.consumeClick()) {
			client.setScreen(new ShadowMenuScreen(null));
		}

		while (toggleCircle.consumeClick()) {
			toggleCircle(client);
		}
	}

	private static void toggleCircle(Minecraft client) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		config.reachCircle = !config.reachCircle;
		config.save();

		if (client.player != null) {
			client.player.sendOverlayMessage(Component.translatable(config.reachCircle ? "shadowmenu.state.on" : "shadowmenu.state.off", Component.translatable("shadowmenu.option.circle")));
		}
	}

	static String version() {
		return Live.version();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
