package shadowmenu.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.resource.language.I18n;

/** Lembra o último servidor em que se entrou mesmo, para voltar com um clique. */
final class LastServer {
	private static ServerInfo seen;

	private LastServer() {
	}

	static void tick(MinecraftClient client) {
		ServerInfo server = client.player == null ? null : client.getCurrentServerEntry();

		if (server == seen) {
			return;
		}

		seen = server;

		// Mundos na rede local e Realms não têm um endereço fixo a que voltar.
		if (server != null && !server.isLocal() && !server.isRealm() && server.address != null && !server.address.isBlank()) {
			ShadowMenuConfig config = ShadowMenuConfig.get();
			config.lastServerName = server.name;
			config.lastServerAddress = server.address;
			config.save();
		}
	}

	static boolean exists() {
		String address = ShadowMenuConfig.get().lastServerAddress;
		return address != null && ServerAddress.isValid(address);
	}

	/** O nome dado na lista; sem um próprio, o endereço. */
	static String label() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		String name = config.lastServerName;
		boolean generic = name == null || name.isBlank() || name.equals("Minecraft Server") || name.equals(I18n.translate("selectServer.defaultName"));
		return generic ? config.lastServerAddress : name;
	}

	static void connect(MinecraftClient client, Screen parent) {
		if (!exists()) {
			return;
		}

		ShadowMenuConfig config = ShadowMenuConfig.get();
		ServerList list = new ServerList(client);
		list.loadFile();
		// Se ainda estiver na lista, usa essa entrada: guarda, por exemplo, a escolha do pacote de recursos.
		ServerInfo server = list.get(config.lastServerAddress);

		if (server == null) {
			server = new ServerInfo(label(), config.lastServerAddress, ServerInfo.ServerType.field_45611);
		}

		ConnectScreen.connect(parent, client, ServerAddress.parse(config.lastServerAddress), server, false, null);
	}
}
