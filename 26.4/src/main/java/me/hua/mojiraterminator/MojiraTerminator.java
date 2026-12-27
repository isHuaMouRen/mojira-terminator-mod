package me.hua.mojiraterminator;

import me.hua.mojiraterminator.config.ConfigManager;
import me.hua.mojiraterminator.network.NetworkManager;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MojiraTerminator implements ModInitializer {
	public static final String MOD_ID = "mojira-terminator";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final String CHAT_PREFIX = "§f§l[§a§lMojira Terminator§f§l]§r ";

	@Override
	public void onInitialize() {
		ConfigManager.load();
		ConfigManager.logFixStates();
		NetworkManager.register();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
