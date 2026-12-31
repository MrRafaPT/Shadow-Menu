package shadowmenu.base;

import net.minecraft.client.util.InputUtil;

import net.minecraft.util.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

/** A parte fixa do mod: o que o jogo só deixa registar ao arrancar. O resto está em {@code shadowmenu.client}. */
public final class BaseMod implements ClientModInitializer {
	public static final String MOD_ID = "shadowmenu";

	@Override
	public void onInitializeClient() {
		key("key.voidkeys.menu", InputUtil.GLFW_KEY_RIGHT_SHIFT);
		key("key.voidkeys.circle", InputUtil.GLFW_KEY_K);

		for (String item : new String[] {"pearl", "wind_charge", "golden_apple", "enchanted_apple", "splash_potion"}) {
			key("key.shadowmenu.quick." + item, InputUtil.UNKNOWN_KEY.getCode());
		}

		VisibleOres.register();
		Live.start();
		BaseCompat.registerHud(id("keystrokes"), (graphics, delta) -> Live.hooks().hud(graphics, delta));
		BaseCompat.hideLevel(() -> Live.hooks().hidesLevel());
		BaseCompat.onWorldRender((matrices, buffers, camera, counter) -> Live.hooks().renderWorld(matrices, buffers, camera, counter));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Live.tick(client);
			Live.hooks().tick(client);
		});
	}

	private static void key(String name, int key) {
		Live.KEYS.put(name, KeyBindingHelper.registerKeyBinding(BaseCompat.keyBinding(name, key)));
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
