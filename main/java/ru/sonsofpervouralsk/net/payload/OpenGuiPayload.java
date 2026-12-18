package ru.sonsofpervouralsk.net.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import ru.sonsofpervouralsk.SonsOfPervouralsk;

/** gui: 0 — выбор роли, 1 — шейкер Кранча. */
public record OpenGuiPayload(int gui) implements CustomPacketPayload {
	public static final Type<OpenGuiPayload> TYPE = new Type<>(
			Identifier.fromNamespaceAndPath(SonsOfPervouralsk.MOD_ID, "open_gui"));

	public static final StreamCodec<ByteBuf, OpenGuiPayload> STREAM_CODEC = StreamCodec.composite(
			net.minecraft.network.codec.ByteBufCodecs.VAR_INT,
			OpenGuiPayload::gui,
			OpenGuiPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
