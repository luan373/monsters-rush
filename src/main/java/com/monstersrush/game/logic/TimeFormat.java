package com.monstersrush.game.logic;

/**
 * Pure helpers for formatting match data shown to players.
 */
public final class TimeFormat {
	private TimeFormat() {
	}

	/** Formats a duration in seconds as {@code MM:SS}. */
	public static String format(long seconds) {
		return String.format("%02d:%02d", seconds / 60, seconds % 60);
	}
}
