package shadowmenu.base;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

/** A parte fixa do mod: o que o jogo só deixa registar ao arrancar. O resto está em {@code shadowmenu.client}. */
public final class BaseMod implements ClientModInitializer {
	public static final String MOD_ID = "shadowmenu";
	public static final RenderStateDataKey<Component> HEALTH = RenderStateDataKey.create(() -> "shadowmenu health");

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(id("main"));
		key(category, "key.voidkeys.menu", InputConstants.KEY_RSHIFT);
		key(category, "key.voidkeys.circle", InputConstants.KEY_K);

		for (String item : new String[] {"pearl", "wind_charge", "golden_apple", "enchanted_apple", "splash_potion"}) {
			key(category, "key.shadowmenu.quick." + item, InputConstants.UNKNOWN.getValue());
		}

		VisibleOres.register();
		Live.start();
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("keystrokes"), (graphics, delta) -> Live.hooks().hud(graphics, delta));
		LevelRenderEvents.END_EXTRACTION.register(context -> Live.hooks().extractWorld(context));
		LevelRenderEvents.BEFORE_TRANSLUCENT_TERRAIN.register(context -> Live.hooks().renderWorld(context));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Live.tick(client);
			Live.hooks().tick(client);
		});
	}

	private static void key(KeyMapping.Category category, String name, int key) {
		Live.KEYS.put(name, KeyMappingHelper.registerKeyMapping(new KeyMapping(name, key, category)));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
