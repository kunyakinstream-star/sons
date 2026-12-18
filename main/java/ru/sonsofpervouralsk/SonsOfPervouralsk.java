package ru.sonsofpervouralsk;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import ru.sonsofpervouralsk.block.ModBlocks;
import ru.sonsofpervouralsk.item.ModItems;
import ru.sonsofpervouralsk.net.ModNetworking;
import ru.sonsofpervouralsk.state.GameStateManager;

public class SonsOfPervouralsk implements ModInitializer {
	public static final String MOD_ID = "sons_of_pervouralsk";

	@Override
	public void onInitialize() {
		ModItems.register();
		ModBlocks.register();
		ModNetworking.registerC2S();
		GameStateManager.init();

		ServerTickEvents.END_SERVER_TICK.register(server -> GameStateManager.tick(server));

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
				GameStateManager.onPlayerJoin(handler.player));
	}
}
