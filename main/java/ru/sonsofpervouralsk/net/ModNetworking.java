package ru.sonsofpervouralsk.net;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import ru.sonsofpervouralsk.net.payload.*;
import ru.sonsofpervouralsk.state.GameStateManager;
import ru.sonsofpervouralsk.state.PlayerState;

public class ModNetworking {
	public static void registerC2S() {
		PayloadTypeRegistry.serverboundPlay().register(SelectRolePayload.TYPE, SelectRolePayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ShakerCraftPayload.TYPE, ShakerCraftPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(SyncStatePayload.TYPE, SyncStatePayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(OpenGuiPayload.TYPE, OpenGuiPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(GameOverPayload.TYPE, GameOverPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(GlitchPayload.TYPE, GlitchPayload.STREAM_CODEC);

		ServerPlayNetworking.registerGlobalReceiver(SelectRolePayload.TYPE, (payload, context) ->
				context.server().execute(() ->
						GameStateManager.setRole(context.player(), payload.role())));

		ServerPlayNetworking.registerGlobalReceiver(ShakerCraftPayload.TYPE, (payload, context) ->
				context.server().execute(() ->
						GameStateManager.craftKransky(context.player(), payload.ingredients())));
	}

	public static void sendOpenRoles(ServerPlayer player) {
		if (ServerPlayNetworking.canSend(player, OpenGuiPayload.TYPE)) {
			ServerPlayNetworking.send(player, new OpenGuiPayload(0));
		}
	}

	public static void sendOpenShaker(ServerPlayer player) {
		if (ServerPlayNetworking.canSend(player, OpenGuiPayload.TYPE)) {
			ServerPlayNetworking.send(player, new OpenGuiPayload(1));
		}
	}

	public static void sendGameOver(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (ServerPlayNetworking.canSend(player, GameOverPayload.TYPE)) {
				ServerPlayNetworking.send(player, new GameOverPayload(GameStateManager.GAME_OVER_SLEEP_TICKS));
			}
		}
	}

	public static void sendGlitch(ServerPlayer player) {
		if (ServerPlayNetworking.canSend(player, GlitchPayload.TYPE)) {
			ServerPlayNetworking.send(player, new GlitchPayload(200));
		}
	}

	public static void sendSync(ServerPlayer player, PlayerState state, boolean active) {
		if (ServerPlayNetworking.canSend(player, SyncStatePayload.TYPE)) {
			ServerPlayNetworking.send(player, new SyncStatePayload(
					state.role, state.drunkenness, state.pressure,
					state.blackoutTicks, state.coalCount, active));
		}
	}
}
