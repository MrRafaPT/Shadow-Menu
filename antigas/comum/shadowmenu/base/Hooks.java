package shadowmenu.base;

import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;

import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.math.Vec3d;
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

/**
 * Tudo o que a parte fixa do mod (mixins e eventos) pede à parte que se troca com o jogo aberto.
 * Aqui nada faz nada: é o que fica se uma versão não tratar de alguma coisa.
 */
public class Hooks {
	/** Chamado no fim da troca, com tudo pronto. */
	public void open(MinecraftClient client) {
	}

	/** Guarda as opções, antes de outra versão as ler. */
	public void save() {
	}

	/** Chamado antes de esta versão ser trocada por outra. */
	public void close(MinecraftClient client) {
	}

	/** Se este ecrã é do mod e tem de fechar quando ele se troca. */
	public boolean owns(Screen screen) {
		return screen != null && screen.getClass().getClassLoader() == this.getClass().getClassLoader();
	}

	public void tick(MinecraftClient client) {
	}

	public void hud(DrawContext graphics, RenderTickCounter delta) {
	}

	public void renderWorld(MatrixStack matrices, VertexConsumerProvider buffers, Vec3d camera, RenderTickCounter counter) {
	}

	public void serverTime(Object connection, long gameTime) {
	}

	public void damage(EntityDamageS2CPacket packet) {
	}

	public void click(InputUtil.Key key) {
	}

	public Screen screen(Screen screen) {
		return screen;
	}

	/** Barras do jogo: {@code hotbar}, {@code food}, {@code heart} e {@code xp}. Devolve true se já desenhou. */
	public boolean sprite(String bar, DrawContext graphics, Identifier sprite, int x, int y, int width, int height) {
		return false;
	}

	public boolean xpProgress(DrawContext graphics, int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height) {
		return false;
	}

	public int levelColor(int original) {
		return original;
	}

	public void food(DrawContext graphics, PlayerEntity player, int top, int right) {
	}

	public Text health(LivingEntity entity) {
		return null;
	}

	public RegistryKey<EquipmentAsset> armor(EquipmentModel.LayerType layer, RegistryKey<EquipmentAsset> asset, ItemStack stack) {
		return asset;
	}

	public boolean hidesTrim(RegistryKey<EquipmentAsset> asset) {
		return false;
	}

	public Identifier itemModel(Identifier model, ItemStack stack) {
		return model;
	}

	public boolean hidesCount(ItemStack stack) {
		return false;
	}

	public void fire(MatrixStack pose) {
	}

	public void handItem(MatrixStack pose, ItemStack stack, boolean firstPerson) {
	}

	public float popScale(float scale) {
		return scale;
	}

	public boolean fullBright() {
		return false;
	}

	/** Se o nível do jogo se esconde, para dar lugar aos pontos. */
	public boolean hidesLevel() {
		return false;
	}

	/** Se a partícula de um efeito com esta cor passa a aviso. */
	public boolean warns(float red, float green, float blue) {
		return false;
	}

	public Sprite warningSprite() {
		return null;
	}
}
