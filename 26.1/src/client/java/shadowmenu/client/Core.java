package shadowmenu.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;

import shadowmenu.base.Hooks;
import shadowmenu.base.VisibleOres;
import shadowmenu.client.ui.Ui;

/** Liga a parte fixa do mod às funções desta versão. */
public final class Core extends Hooks {
	public Core() {
		ShadowMenuConfig.get();
		ShadowMenuClient.start();
		XpPoints.start();
	}

	@Override
	public void close(Minecraft client) {
		QuickUse.stop(client);
		Discord.stop();
	}

	@Override
	public void save() {
		ShadowMenuConfig.get().save();
	}

	@Override
	public void tick(Minecraft client) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		ReachAlerts.tick(client);
		VisibleOres.set(client, config.enabled && config.visibleOres);
		LastServer.tick(client);
		Discord.tick(client);
		QuickUse.tick(client);
		ShadowMenuClient.tick(client);
	}

	@Override
	public void hud(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		XpPoints.draw(graphics);
		KeystrokesHud.extractHud(graphics, delta);
	}

	@Override
	public void extractWorld(LevelExtractionContext context) {
		ReachCircle.extract(context);
	}

	@Override
	public void renderWorld(LevelRenderContext context) {
		ReachCircle.render(context);
	}

	@Override
	public void serverTime(Object connection, long gameTime) {
		TpsTracker.onServerTime(connection, gameTime);
	}

	@Override
	public void damage(ClientboundDamageEventPacket packet) {
		ReachAlerts.onDamage(packet);
	}

	@Override
	public void click(InputConstants.Key key) {
		CpsCounter.onClick(key);
	}

	@Override
	public Screen screen(Screen screen) {
		return HomeScreen.replace(screen);
	}

	@Override
	public boolean sprite(String bar, GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height) {
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled) {
			return false;
		}

		switch (bar) {
		case "hotbar" -> {
			if (config.hotbarColor.custom) {
				graphics.blitSprite(pipeline, sprite, x, y, width, height, config.hotbarColor.picked());
				return true;
			}
		}
		case "xp" -> {
			if (config.xpColor.custom) {
				graphics.blitSprite(pipeline, ShadowMenuClient.id("hud/xp_background"), x, y, width, height, config.xpColor.picked());
				return true;
			}
		}
		case "food" -> {
			FoodIcon.Replacement replacement = FoodIcon.replace(sprite);

			if (replacement != null) {
				graphics.blitSprite(pipeline, replacement.sprite(), x, y, width, height, replacement.color());
				return true;
			}
		}
		case "heart" -> {
			String path = sprite.getPath();
			boolean normal = path.startsWith("hud/heart/full") || path.startsWith("hud/heart/half")
					|| path.startsWith("hud/heart/hardcore_full") || path.startsWith("hud/heart/hardcore_half");

			// Veneno, wither, congelado e absorção continuam com as cores do jogo.
			if (config.healthColor.custom && normal) {
				int color = config.healthColor.picked();
				graphics.blitSprite(pipeline, ShadowMenuClient.id(path.contains("half") ? "hud/heart_half" : "hud/heart_full"), x, y, width, height,
						path.contains("blinking") ? Ui.mix(0.6f, color, 0xFFFFFFFF) : color);
				return true;
			}
		}
		default -> {
		}
		}

		return false;
	}

	@Override
	public boolean xpProgress(GuiGraphicsExtractor graphics, RenderPipeline pipeline, int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height) {
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled || !config.xpColor.custom) {
			return false;
		}

		graphics.blitSprite(pipeline, ShadowMenuClient.id("hud/xp_progress"), textureWidth, textureHeight, u, v, x, y, width, height, config.xpColor.picked());
		return true;
	}

	@Override
	public int levelColor(int original) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		return config.enabled ? config.xpColor.color(original) : original;
	}

	@Override
	public void food(GuiGraphicsExtractor graphics, Player player, int top, int right) {
		Saturation.draw(graphics, player, top, right);
	}

	@Override
	public Component health(LivingEntity entity) {
		return HealthIndicator.text(entity);
	}

	@Override
	public ResourceKey<EquipmentAsset> armor(EquipmentClientInfo.LayerType layer, ResourceKey<EquipmentAsset> asset, ItemStack stack) {
		return ArmorDurability.asset(layer, asset, stack);
	}

	@Override
	public boolean hidesTrim(ResourceKey<EquipmentAsset> asset) {
		return ArmorDurability.hidesTrim(asset);
	}

	@Override
	public Identifier itemModel(Identifier model, ItemStack stack) {
		return AppleCount.itemModel(ArmorDurability.itemModel(model, stack), stack);
	}

	@Override
	public boolean hidesCount(ItemStack stack) {
		return AppleCount.applies(stack);
	}

	@Override
	public void fire(PoseStack pose) {
		SmallView.fire(pose);
	}

	@Override
	public void handItem(PoseStack pose, ItemStack stack, ItemDisplayContext context) {
		SmallView.item(pose, stack, context);
	}

	@Override
	public float popScale(float scale) {
		return SmallView.popScale(scale);
	}

	@Override
	public boolean fullBright() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		return config.enabled && config.fullBright;
	}

	@Override
	public boolean warns(float red, float green, float blue) {
		return InvisibleWarning.applies(red, green, blue);
	}

	@Override
	public TextureAtlasSprite warningSprite() {
		return InvisibleWarning.sprite();
	}
}
