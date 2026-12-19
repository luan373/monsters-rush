package com.monstersrush.game.logic;

/**
 * Pure helpers for explosion-related math, separated from the game loop so the
 * "Crystal is only damaged when actually within blast range" invariant can be
 * unit-tested.
 */
public final class ExplosionLogic {
	private ExplosionLogic() {
	}

	/**
	 * True when a target at the given squared distance from the explosion centre
	 * is within the effective blast radius.
	 */
	public static boolean inRange(double distanceSqr, double radius) {
		return distanceSqr <= radius * radius;
	}
}
