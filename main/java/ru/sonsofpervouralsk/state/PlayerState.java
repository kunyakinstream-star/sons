package ru.sonsofpervouralsk.state;

import java.util.UUID;

public class PlayerState {
	public final UUID id;
	public PlayerRole role = PlayerRole.NONE;

	/** 0 = трезв, 100 = полное опьянение (отключка). */
	public float drunkenness = 0;
	/** 0 = норма, 100 = смерть от жара. */
	public float pressure = 0;

	public int coalCount = 0;
	public int blackoutTicks = 0;
	public int poemCooldown = 0;
	public int goshanTimer = 2400;
	public int shakerCooldown = 0;
	public int vomitTimer = 0;

	public PlayerState(UUID id) {
		this.id = id;
	}
}
