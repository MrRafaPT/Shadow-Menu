package shadowmenu.mixin;

import java.util.ArrayList;
import java.util.List;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.PackRepository;

import shadowmenu.base.Live;

/** Junta as texturas de uma versão trocada com o jogo aberto. */
@Mixin(PackRepository.class)
abstract class PackRepositoryMixin {
	@ModifyReturnValue(method = "openAllSelected", at = @At("RETURN"))
	private List<PackResources> shadowmenu$live(List<PackResources> packs) {
		Minecraft client = Minecraft.getInstance();
		PackRepository own = client == null ? null : client.getResourcePackRepository();

		// Ao arrancar o jogo ainda não tem o repositório guardado; os mundos usam outro, só de dados.
		if (own != null && own != (Object) this) {
			return packs;
		}

		PackResources live = Live.resources();

		if (live == null) {
			return packs;
		}

		List<PackResources> all = new ArrayList<>(packs);
		all.add(live);
		return all;
	}
}
