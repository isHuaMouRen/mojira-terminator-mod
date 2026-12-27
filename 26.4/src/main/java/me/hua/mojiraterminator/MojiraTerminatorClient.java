package me.hua.mojiraterminator;

import me.hua.mojiraterminator.config.ConfigManager;
import me.hua.mojiraterminator.network.ClientFixStatusPayload;
import me.hua.mojiraterminator.network.NetworkManager;
import me.hua.mojiraterminator.network.ServerFixStatusPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class MojiraTerminatorClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ConfigManager.load();

		ClientPlayNetworking.registerGlobalReceiver(
			ServerFixStatusPayload.TYPE,
			(payload, context) -> {
				Set<String> bothSideFixes = ConfigManager.getBothSideFixes();
				List<String> clientEnabled = ConfigManager.getEnabledFixes(bothSideFixes);
				List<String> serverEnabledClientDisabled = new ArrayList<>();
				List<String> serverDisabledClientEnabled = new ArrayList<>();

				for (String fixId : bothSideFixes) {
					boolean serverEnabled = payload.enabledFixes().contains(fixId);
					boolean clientEnabledFix = clientEnabled.contains(fixId);
					if (serverEnabled && !clientEnabledFix) {
						serverEnabledClientDisabled.add(fixId);
					} else if (!serverEnabled && clientEnabledFix) {
						serverDisabledClientEnabled.add(fixId);
					}
				}

				if (serverEnabledClientDisabled.isEmpty() && serverDisabledClientEnabled.isEmpty()) {
					return;
				}

				String mismatchText = NetworkManager.formatMismatch(
					serverEnabledClientDisabled,
					serverDisabledClientEnabled
				);
				MojiraTerminator.LOGGER.warn("Server-client configuration mismatch: {}", mismatchText);
				Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(Component.literal(
					MojiraTerminator.CHAT_PREFIX
						+ "§eConfiguration mismatch: "
						+ mismatchText
				));
			}
		);

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
			ClientPlayNetworking.send(new ClientFixStatusPayload(
				ConfigManager.getEnabledFixes(ConfigManager.getBothSideFixes())
			))
		);
	}
}
