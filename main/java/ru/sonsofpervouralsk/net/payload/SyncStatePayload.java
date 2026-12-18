package ru.sonsofpervouralsk.net.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import ru.sonsofpervouralsk.SonsOfPervouralsk;
import ru.sonsofpervouralsk.state.PlayerRole;

public record SyncStatePayload(byte role, float drunkenness, float pressure,
							   int blackoutTicks, int coalCount, boolean active) implements CustomPacketPayload {
	public static final Type<SyncStatePayload> TYPE = new Type<>(
			Identifier.fromNamespaceAndPath(SonsOfPervouralsk.MOD_ID, "sync_state"));

	public static final StreamCodec<ByteBuf, SyncStatePayload> STREAM_CODEC = StreamCodec.ofMember(
			SyncStatePayload::write,
			SyncStatePayload::new);

	public SyncStatePayload(PlayerRole role, float drunkenness, float pressure,
						  int blackoutTicks, int coalCount, boolean active) {
		this((byte) role.ordinal(), drunkenness, pressure, blackoutTicks, coalCount, active);
	}

	private SyncStatePayload(ByteBuf buf) {
		this(buf.readByte(), buf.readFloat(), buf.readFloat(), VarInt.read(buf), VarInt.read(buf), buf.readBoolean());
	}

	private void write(ByteBuf buf) {
		buf.writeByte(role);
		buf.writeFloat(drunkenness);
		buf.writeFloat(pressure);
		VarInt.write(buf, blackoutTicks);
		VarInt.write(buf, coalCount);
		buf.writeBoolean(active);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
