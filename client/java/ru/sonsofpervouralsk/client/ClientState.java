package ru.sonsofpervouralsk.client;

import ru.sonsofpervouralsk.net.payload.SyncStatePayload;
import ru.sonsofpervouralsk.state.PlayerRole;

public class ClientState {
	public static PlayerRole role = PlayerRole.NONE;
	public static float drunkenness = 0;
	public static float pressure = 0;
	public static int blackoutTicks = 0;
	public static int coalCount = 0;
	public static boolean active = false;

	public static int glitchTicks = 0;
	public static int gameOverTicks = 0;

	public static void update(SyncStatePayload payload) {
		role = PlayerRole.values()[payload.role() & 0xFF];
		drunkenness = payload.drunkenness();
		pressure = payload.pressure();
		blackoutTicks = payload.blackoutTicks();
		coalCount = payload.coalCount();
		active = payload.active();
	}

	public static void onGameOver(int sleepTicks) {
		gameOverTicks = sleepTicks;
	}

	public static void onGlitch(int ticks) {
		glitchTicks = Math.max(glitchTicks, ticks);
	}

	public static boolean isBlackedOut() {
		return blackoutTicks > 0;
	}
}
