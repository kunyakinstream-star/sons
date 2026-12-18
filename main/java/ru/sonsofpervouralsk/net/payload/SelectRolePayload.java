package ru.sonsofpervouralsk.net.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import ru.sonsofpervouralsk.SonsOfPervouralsk;
import ru.sonsofpervouralsk.state.PlayerRole;

public record SelectRolePayload(PlayerRole role) implements CustomPacketPayload {
	public static final Type<SelectRolePayload> TYPE = new Type<>(
			Identifier.fromNamespaceAndPath(SonsOfPervouralsk.MOD_ID, "select_role"));

	public static final StreamCodec<ByteBuf, SelectRolePayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.BYTE.map(b -> PlayerRole.values()[b & 0xFF], r -> (byte) r.ordinal()),
			SelectRolePayload::role,
			SelectRolePayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
