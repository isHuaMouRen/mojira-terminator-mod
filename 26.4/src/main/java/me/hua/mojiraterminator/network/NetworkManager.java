package me.hua.mojiraterminator.network;

import me.hua.mojiraterminator.MojiraTerminator;
import me.hua.mojiraterminator.config.ConfigManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class NetworkManager {
	private NetworkManager() {
	}

	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(
			ClientFixStatusPayload.TYPE,
			ClientFixStatusPayload.CODEC
		);
		PayloadTypeRegistry.clientboundPlay().register(
			ServerFixStatusPayload.TYPE,
			ServerFixStatusPayload.CODEC
		);

		ServerPlayNetworking.registerGlobalReceiver(
			ClientFixStatusPayload.TYPE,
			(payload, context) -> {
				ServerPlayer player = context.player();
				Set<String> bothSideFixes = ConfigManager.getBothSideFixes();
				List<String> clientEnabled = payload.enabledFixes();

				List<String> serverEnabledClientDisabled = new ArrayList<>();
				List<String> serverDisabledClientEnabled = new ArrayList<>();

				for (String fixId : bothSideFixes) {
					boolean serverEnabled = ConfigManager.isEnabled(fixId);
					boolean clientEnabledFix = clientEnabled.contains(fixId);
					if (serverEnabled && !clientEnabledFix) {
						serverEnabledClientDisabled.add(fixId);
					} else if (!serverEnabled && clientEnabledFix) {
						serverDisabledClientEnabled.add(fixId);
					}
				}

				ServerFixStatusPayload serverStatus = new ServerFixStatusPayload(
					ConfigManager.getEnabledFixes(bothSideFixes)
				);
				ServerPlayNetworking.send(player, serverStatus);

				List<String> allMismatch = new ArrayList<>();
				allMismatch.addAll(serverEnabledClientDisabled);
				allMismatch.addAll(serverDisabledClientEnabled);
				if (allMismatch.isEmpty()) {
					return;
				}

				String mismatchText = formatMismatch(
					serverEnabledClientDisabled,
					serverDisabledClientEnabled
				);
				MojiraTerminator.LOGGER.warn(
					"Player {} has Mojira Terminator configuration mismatches: {}",
					player.getName().getString(),
					mismatchText
				);
			}
		);
	}

	public static String formatMismatch(
		List<String> serverEnabledClientDisabled,
		List<String> serverDisabledClientEnabled
	) {
		List<String> parts = new ArrayList<>();
		if (!serverEnabledClientDisabled.isEmpty()) {
			parts.add("server enabled / client disabled: §e§l" + String.join(", ", serverEnabledClientDisabled));
		}
		if (!serverDisabledClientEnabled.isEmpty()) {
			parts.add("server disabled / client enabled: §e§l" + String.join(", ", serverDisabledClientEnabled));
		}
		return String.join("; ", parts);
	}
}
