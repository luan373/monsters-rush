package com.monstersrush.game.logic;

/**
 * Pure math behind the colored health bar shown on wave monsters' name tags.
 * Separated from rendering/entity code so it can be unit-tested.
 */
public final class HealthBarLogic {
	public static final int SEGMENTS = 10;

	private HealthBarLogic() {
	}

	/** Filled segments (0..SEGMENTS); any living monster shows at least one. */
	public static int filledSegments(float health, float maxHealth) {
		if (maxHealth <= 0.0f || health <= 0.0f) {
			return 0;
		}
		float ratio = Math.min(1.0f, health / maxHealth);
		return Math.max(1, Math.min(SEGMENTS, (int) Math.ceil(ratio * SEGMENTS)));
	}

	/** Minecraft formatting code for the bar color: green/yellow/red by HP ratio. */
	public static String colorCode(float health, float maxHealth) {
		float ratio = maxHealth <= 0.0f ? 0.0f : health / maxHealth;
		if (ratio > 0.6f) {
			return "§a";
		}
		if (ratio > 0.3f) {
			return "§e";
		}
		return "§c";
	}
}
