package com.monstersrush.game;

/**
 * Central place for every tunable numeric value of the game.
 * Avoids magic numbers scattered across the code (see FASE_1.md §4).
 *
 * All durations are in ticks (20 ticks = 1 second).
 */
public final class GameConfig {
	private GameConfig() {
	}

	// --- Match timing -------------------------------------------------------
	/** Preparation window before the first wave starts. */
	public static final int PREPARATION_TICKS = 20 * 30;
	/** Rest window between waves. */
	public static final int INTERMISSION_TICKS = 20 * 15;
	/** How long before the next wave the warning is broadcast. */
	public static final int WAVE_WARNING_TICKS = 20 * 5;

	// --- Crystal ------------------------------------------------------------
	/** Starting health of the Crystal. */
	public static final int CRYSTAL_MAX_HEALTH = 100;
	/**
	 * Horizontal radius (blocks) of the protected floor zone around the Crystal.
	 * The zone is a (radius*2+1) × (radius*2+1) square at the Crystal's Y level:
	 * with radius 3 that is the 7×7 floor the Crystal stands on.
	 */
	public static final int PROTECTED_ZONE_RADIUS = 3;

	// --- Spawning -----------------------------------------------------------
	/** Horizontal distance from the Crystal where monsters spawn. */
	public static final int SPAWN_RADIUS = 12;
	/** Vertical search range (blocks) when locating a spawn surface. */
	public static final int SPAWN_Y_SEARCH = 6;
	/** Maximum attempts to find a valid, loaded, non-solid spawn position. */
	public static final int SPAWN_ATTEMPTS = 12;

	// --- Wave scaling -------------------------------------------------------
	/** Number of monsters in wave 1. */
	public static final int BASE_MONSTERS = 3;
	/** Extra monsters added per wave. */
	public static final int MONSTERS_PER_WAVE = 2;
	/** Hard cap on monsters per wave. */
	public static final int MAX_MONSTERS_PER_WAVE = 40;
	/** Roughly one creeper every N monsters; the rest are spiders. */
	public static final int CREEPER_EVERY = 3;

	/**
	 * Wave at which each successive attack direction unlocks.
	 * Index 0 is the initial single side; index 3 is the fourth (all sides).
	 * A new side opens every two waves: 1 -> 3 -> 5 -> 7.
	 */
	public static final int[] DIRECTION_UNLOCK_WAVES = {1, 3, 5, 7};

	// --- Monster combat -----------------------------------------------------
	/** Damage dealt by a spider bite to the Crystal. */
	public static final float SPIDER_BITE_DAMAGE = 5.0f;
	/** Ticks between spider bites. */
	public static final int SPIDER_ATTACK_COOLDOWN_TICKS = 20;
	/** Distance (blocks) at which a creeper lights its fuse. */
	public static final double CREEPER_FUSE_RANGE = 3.0;
	/** Damage dealt to the Crystal by a creeper explosion in range. */
	public static final float CREEPER_EXPLOSION_DAMAGE = 25.0f;
	/** Radius (blocks) within which an explosion damages the Crystal. */
	public static final double CREEPER_EXPLOSION_RADIUS = 4.0;

	// --- Arena lookup -------------------------------------------------------
	/** How far the start button searches for a Crystal. */
	public static final int ARENA_CRYSTAL_SEARCH_RADIUS = 64;

	// --- Difficulty escalation ---------------------------------------------
	/**
	 * Monster damage multiplier applied each wave so later waves hurt more.
	 * damage = base * (1 + ESCALATION_STEP * (wave - 1))
	 */
	public static final float DAMAGE_ESCALATION_STEP = 0.05f;
}
