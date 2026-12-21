package com.monstersrush.game.logic;

import com.monstersrush.game.GameConfig;

/**
 * Monster archetypes that can appear in a wave, along with the wave they unlock
 * at and their base spawn weight. Pure data so {@link WaveLogic} stays
 * world-independent and unit-testable.
 */
public enum MonsterType {
	SPIDER(GameConfig.SPIDER_UNLOCK_WAVE, GameConfig.SPIDER_BASE_WEIGHT),
	CREEPER(GameConfig.CREEPER_UNLOCK_WAVE, GameConfig.CREEPER_BASE_WEIGHT),
	ZOMBIE(GameConfig.ZOMBIE_UNLOCK_WAVE, GameConfig.ZOMBIE_BASE_WEIGHT),
	SKELETON(GameConfig.SKELETON_UNLOCK_WAVE, GameConfig.SKELETON_BASE_WEIGHT),
	VEX(GameConfig.VEX_UNLOCK_WAVE, GameConfig.VEX_BASE_WEIGHT);

	private final int unlockWave;
	private final int baseWeight;

	MonsterType(int unlockWave, int baseWeight) {
		this.unlockWave = unlockWave;
		this.baseWeight = baseWeight;
	}

	public int unlockWave() {
		return unlockWave;
	}

	public boolean isUnlockedAt(int wave) {
		return wave >= unlockWave;
	}

	/**
	 * Spawn weight for this type at the given wave. Zero while locked; after
	 * unlocking it grows slowly each wave so late waves stay varied instead of
	 * being dominated by the first monster type.
	 */
	public int weightAt(int wave) {
		if (!isUnlockedAt(wave)) {
			return 0;
		}
		return baseWeight + Math.max(0, wave - unlockWave) * GameConfig.MONSTER_WEIGHT_PER_WAVE;
	}
}
