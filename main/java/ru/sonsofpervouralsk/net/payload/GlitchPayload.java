package ru.sonsofpervouralsk.net.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import ru.sonsofpervouralsk.SonsOfPervouralsk;

public record GlitchPayload(int ticks) implements CustomPacketPayload {
	public static final Type<GlitchPayload> TYPE = new Type<>(
			Identifier.fromNamespaceAndPath(SonsOfPervouralsk.MOD_ID, "glitch"));

	public static final StreamCodec<ByteBuf, GlitchPayload> STREAM_CODEC = StreamCodec.composite(
			net.minecraft.network.codec.ByteBufCodecs.VAR_INT,
			GlitchPayload::ticks,
			GlitchPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
