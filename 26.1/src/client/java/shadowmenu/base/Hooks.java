package shadowmenu.base;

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

/**
 * Tudo o que a parte fixa do mod (mixins e eventos) pede à parte que se troca com o jogo aberto.
 * Aqui nada faz nada: é o que fica se uma versão não tratar de alguma coisa.
 */
public class Hooks {
	/** Chamado no fim da troca, com tudo pronto. */
	public void open(Minecraft client) {
	}

	/** Guarda as opções, antes de outra versão as ler. */
	public void save() {
	}

	/** Chamado antes de esta versão ser trocada por outra. */
	public void close(Minecraft client) {
	}

	/** Se este ecrã é do mod e tem de fechar quando ele se troca. */
	public boolean owns(Screen screen) {
		return screen != null && screen.getClass().getClassLoader() == this.getClass().getClassLoader();
	}

	public void tick(Minecraft client) {
	}

	public void hud(GuiGraphicsExtractor graphics, DeltaTracker delta) {
	}

	public void extractWorld(LevelExtractionContext context) {
	}

	public void renderWorld(LevelRenderContext context) {
	}

	public void serverTime(Object connection, long gameTime) {
	}

	public void damage(ClientboundDamageEventPacket packet) {
	}

	public void click(InputConstants.Key key) {
	}

	public Screen screen(Screen screen) {
		return screen;
	}

	/** Barras do jogo: {@code hotbar}, {@code food}, {@code heart} e {@code xp}. Devolve true se já desenhou. */
	public boolean sprite(String bar, GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height) {
		return false;
	}

	public boolean xpProgress(GuiGraphicsExtractor graphics, RenderPipeline pipeline, int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height) {
		return false;
	}

	public int levelColor(int original) {
		return original;
	}

	public void food(GuiGraphicsExtractor graphics, Player player, int top, int right) {
	}

	public Component health(LivingEntity entity) {
		return null;
	}

	public ResourceKey<EquipmentAsset> armor(EquipmentClientInfo.LayerType layer, ResourceKey<EquipmentAsset> asset, ItemStack stack) {
		return asset;
	}

	public boolean hidesTrim(ResourceKey<EquipmentAsset> asset) {
		return false;
	}

	public Identifier itemModel(Identifier model, ItemStack stack) {
		return model;
	}

	public boolean hidesCount(ItemStack stack) {
		return false;
	}

	public void fire(PoseStack pose) {
	}

	public void handItem(PoseStack pose, ItemStack stack, ItemDisplayContext context) {
	}

	public float popScale(float scale) {
		return scale;
	}

	public boolean fullBright() {
		return false;
	}

	/** Se a partícula de um efeito com esta cor passa a aviso. */
	public boolean warns(float red, float green, float blue) {
		return false;
	}

	public TextureAtlasSprite warningSprite() {
		return null;
	}
}
