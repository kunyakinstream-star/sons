package ru.sonsofpervouralsk.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import ru.sonsofpervouralsk.SonsOfPervouralsk;
import ru.sonsofpervouralsk.net.payload.*;

public class SonsOfPervouralskClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(SyncStatePayload.TYPE, (payload, context) ->
				context.client().execute(() -> ClientState.update(payload)));

		ClientPlayNetworking.registerGlobalReceiver(OpenGuiPayload.TYPE, (payload, context) ->
				context.client().execute(() -> {
					if (payload.gui() == 0) {
						context.client().setScreenAndShow(new RoleSelectionScreen());
					} else if (payload.gui() == 1) {
						context.client().setScreenAndShow(new ShakerScreen());
					}
				}));

		ClientPlayNetworking.registerGlobalReceiver(GameOverPayload.TYPE, (payload, context) ->
				context.client().execute(() -> ClientState.onGameOver(payload.sleepTicks())));

		ClientPlayNetworking.registerGlobalReceiver(GlitchPayload.TYPE, (payload, context) ->
				context.client().execute(() -> ClientState.onGlitch(payload.ticks())));

		HudElementRegistry.addLast(
				Identifier.fromNamespaceAndPath(SonsOfPervouralsk.MOD_ID, "hud_bars"),
				ClientEffects::render);

		ClientTickEvents.END_CLIENT_TICK.register(ClientEffects::tick);
	}
}
