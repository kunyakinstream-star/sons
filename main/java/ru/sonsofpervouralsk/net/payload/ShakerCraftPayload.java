package ru.sonsofpervouralsk.net.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import ru.sonsofpervouralsk.SonsOfPervouralsk;

import java.util.List;

public record ShakerCraftPayload(List<String> ingredients) implements CustomPacketPayload {
	public static final Type<ShakerCraftPayload> TYPE = new Type<>(
			Identifier.fromNamespaceAndPath(SonsOfPervouralsk.MOD_ID, "shaker_craft"));

	public static final StreamCodec<ByteBuf, ShakerCraftPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(3)),
			ShakerCraftPayload::ingredients,
			ShakerCraftPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
