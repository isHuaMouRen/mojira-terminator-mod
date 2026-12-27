package me.hua.mojiraterminator.network;

import me.hua.mojiraterminator.MojiraTerminator;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public record ServerFixStatusPayload(List<String> enabledFixes) implements CustomPacketPayload {
	public static final Type<ServerFixStatusPayload> TYPE =
		new Type<>(Identifier.fromNamespaceAndPath(MojiraTerminator.MOD_ID, "server_fix_status"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ServerFixStatusPayload> CODEC =
		ByteBufCodecs.collection(ArrayList::new, ByteBufCodecs.STRING_UTF8)
			.<RegistryFriendlyByteBuf>cast()
			.map(ServerFixStatusPayload::new, payload -> new ArrayList<>(payload.enabledFixes()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
