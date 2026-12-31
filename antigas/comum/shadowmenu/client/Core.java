package shadowmenu.client;

import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;

import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.text.Text;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.util.Identifier;
import net.minecraft.registry.RegistryKey;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.EquipmentAsset;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.math.Vec3d;
import shadowmenu.base.Hooks;
import shadowmenu.client.compat.Gfx;
import shadowmenu.base.VisibleOres;
import shadowmenu.client.ui.Ui;

/** Liga a parte fixa do mod às funções desta versão. */
public final class Core extends Hooks {
	public Core() {
		ShadowMenuConfig.get();
		ShadowMenuClient.start();
	}

	@Override
	public void close(MinecraftClient client) {
		QuickUse.stop(client);
		Discord.stop();
	}

	@Override
	public void save() {
		ShadowMenuConfig.get().save();
	}

	@Override
	public void tick(MinecraftClient client) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		ReachAlerts.tick(client);
		VisibleOres.set(client, config.enabled && config.visibleOres);
		LastServer.tick(client);
		Discord.tick(client);
		QuickUse.tick(client);
		ShadowMenuClient.tick(client);
	}

	@Override
	public void hud(DrawContext graphics, RenderTickCounter delta) {
		XpPoints.draw(graphics);
		KeystrokesHud.extractHud(graphics, delta);
	}

	@Override
	public void renderWorld(MatrixStack matrices, VertexConsumerProvider buffers, Vec3d camera, RenderTickCounter counter) {
		ReachCircle.render(matrices, buffers, camera, counter);
	}

	@Override
	public void serverTime(Object connection, long gameTime) {
		TpsTracker.onServerTime(connection, gameTime);
	}

	@Override
	public void damage(EntityDamageS2CPacket packet) {
		ReachAlerts.onDamage(packet);
	}

	@Override
	public void click(InputUtil.Key key) {
		CpsCounter.onClick(key);
	}

	@Override
	public Screen screen(Screen screen) {
		return HomeScreen.replace(screen);
	}

	@Override
	public boolean sprite(String bar, DrawContext graphics, Identifier sprite, int x, int y, int width, int height) {
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled) {
			return false;
		}

		switch (bar) {
		case "hotbar" -> {
			if (config.hotbarColor.custom) {
				Gfx.sprite(graphics, sprite, x, y, width, height, config.hotbarColor.picked());
				return true;
			}
		}
		case "xp" -> {
			if (config.xpColor.custom) {
				Gfx.sprite(graphics, ShadowMenuClient.id("hud/xp_background"), x, y, width, height, config.xpColor.picked());
				return true;
			}
		}
		case "food" -> {
			FoodIcon.Replacement replacement = FoodIcon.replace(sprite);

			if (replacement != null) {
				Gfx.sprite(graphics, replacement.sprite(), x, y, width, height, replacement.color());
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
				Gfx.sprite(graphics, ShadowMenuClient.id(path.contains("half") ? "hud/heart_half" : "hud/heart_full"), x, y, width, height,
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
	public boolean xpProgress(DrawContext graphics, int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height) {
		ShadowMenuConfig config = ShadowMenuConfig.get();

		if (!config.enabled || !config.xpColor.custom) {
			return false;
		}

		graphics.enableScissor(x, y, x + width, y + height);
		Gfx.sprite(graphics, ShadowMenuClient.id("hud/xp_progress"), x - u, y - v, textureWidth, textureHeight, config.xpColor.picked());
		graphics.disableScissor();
		return true;
	}

	@Override
	public int levelColor(int original) {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		return config.enabled ? config.xpColor.color(original) : original;
	}

	@Override
	public void food(DrawContext graphics, PlayerEntity player, int top, int right) {
		Saturation.draw(graphics, player, top, right);
	}

	@Override
	public Text health(LivingEntity entity) {
		return HealthIndicator.text(entity);
	}

	@Override
	public RegistryKey<EquipmentAsset> armor(EquipmentModel.LayerType layer, RegistryKey<EquipmentAsset> asset, ItemStack stack) {
		return ArmorDurability.asset(layer, asset, stack);
	}

	@Override
	public boolean hidesTrim(RegistryKey<EquipmentAsset> asset) {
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
	public void fire(MatrixStack pose) {
		SmallView.fire(pose);
	}

	@Override
	public void handItem(MatrixStack pose, ItemStack stack, boolean firstPerson) {
		SmallView.item(pose, stack, firstPerson);
	}

	@Override
	public float popScale(float scale) {
		return SmallView.popScale(scale);
	}

	@Override
	public boolean hidesLevel() {
		return XpPoints.enabled();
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
	public Sprite warningSprite() {
		return InvisibleWarning.sprite();
	}
}
