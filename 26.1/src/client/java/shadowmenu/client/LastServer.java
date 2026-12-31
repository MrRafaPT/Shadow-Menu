package shadowmenu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.language.I18n;

/** Lembra o último servidor em que se entrou mesmo, para voltar com um clique. */
final class LastServer {
	private static ServerData seen;

	private LastServer() {
	}

	static void tick(Minecraft client) {
		ServerData server = client.player == null ? null : client.getCurrentServer();

		if (server == seen) {
			return;
		}

		seen = server;

		// Mundos na rede local e Realms não têm um endereço fixo a que voltar.
		if (server != null && !server.isLan() && !server.isRealm() && server.ip != null && !server.ip.isBlank()) {
			ShadowMenuConfig config = ShadowMenuConfig.get();
			config.lastServerName = server.name;
			config.lastServerAddress = server.ip;
			config.save();
		}
	}

	static boolean exists() {
		String address = ShadowMenuConfig.get().lastServerAddress;
		return address != null && ServerAddress.isValidAddress(address);
	}

	/** O nome dado na lista; sem um próprio, o endereço. */
	static String label() {
		ShadowMenuConfig config = ShadowMenuConfig.get();
		String name = config.lastServerName;
		boolean generic = name == null || name.isBlank() || name.equals("Minecraft Server") || name.equals(I18n.get("selectServer.defaultName"));
		return generic ? config.lastServerAddress : name;
	}

	static void connect(Minecraft client, Screen parent) {
		if (!exists()) {
			return;
		}

		ShadowMenuConfig config = ShadowMenuConfig.get();
		ServerList list = new ServerList(client);
		list.load();
		// Se ainda estiver na lista, usa essa entrada: guarda, por exemplo, a escolha do pacote de recursos.
		ServerData server = list.get(config.lastServerAddress);

		if (server == null) {
			server = new ServerData(label(), config.lastServerAddress, ServerData.Type.OTHER);
		}

		ConnectScreen.startConnecting(parent, client, ServerAddress.parseString(config.lastServerAddress), server, false, null);
	}
}
