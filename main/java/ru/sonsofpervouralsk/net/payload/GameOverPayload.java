package ru.sonsofpervouralsk.net.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import ru.sonsofpervouralsk.SonsOfPervouralsk;

public record GameOverPayload(int sleepTicks) implements CustomPacketPayload {
	public static final Type<GameOverPayload> TYPE = new Type<>(
			Identifier.fromNamespaceAndPath(SonsOfPervouralsk.MOD_ID, "game_over"));

	public static final StreamCodec<ByteBuf, GameOverPayload> STREAM_CODEC = StreamCodec.composite(
			net.minecraft.network.codec.ByteBufCodecs.VAR_INT,
			GameOverPayload::sleepTicks,
			GameOverPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
