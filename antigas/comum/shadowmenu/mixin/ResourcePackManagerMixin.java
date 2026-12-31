package shadowmenu.mixin;

import java.util.ArrayList;
import java.util.List;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackManager;

import shadowmenu.base.Live;

/** Junta as texturas de uma versão trocada com o jogo aberto. */
@Mixin(ResourcePackManager.class)
abstract class ResourcePackManagerMixin {
	@ModifyReturnValue(method = "createResourcePacks", at = @At("RETURN"))
	private List<ResourcePack> shadowmenu$live(List<ResourcePack> packs) {
		MinecraftClient client = MinecraftClient.getInstance();
		ResourcePackManager own = client == null ? null : client.getResourcePackManager();

		// Ao arrancar o jogo ainda não tem o seu guardado; os mundos usam outro, só de dados.
		if (own != null && own != (Object) this) {
			return packs;
		}

		ResourcePack live = Live.resources();

		if (live == null) {
			return packs;
		}

		List<ResourcePack> all = new ArrayList<>(packs);
		all.add(live);
		return all;
	}
}
