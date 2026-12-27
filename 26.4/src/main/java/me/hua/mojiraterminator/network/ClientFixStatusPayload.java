package me.hua.mojiraterminator.network;

import me.hua.mojiraterminator.MojiraTerminator;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public record ClientFixStatusPayload(List<String> enabledFixes) implements CustomPacketPayload {
	public static final Type<ClientFixStatusPayload> TYPE =
		new Type<>(Identifier.fromNamespaceAndPath(MojiraTerminator.MOD_ID, "client_fix_status"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ClientFixStatusPayload> CODEC =
		ByteBufCodecs.collection(ArrayList::new, ByteBufCodecs.STRING_UTF8)
			.<RegistryFriendlyByteBuf>cast()
			.map(ClientFixStatusPayload::new, payload -> new ArrayList<>(payload.enabledFixes()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
