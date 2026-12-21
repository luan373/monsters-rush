package com.monstersrush.game.logic;

import com.monstersrush.game.AttackDirection;
import com.monstersrush.game.GameConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure, world-independent math for wave progression.
 *
 * <p>Kept free of any {@code ServerLevel}/{@code GameManager} dependency so the
 * rules can be unit-tested without booting a game.</p>
 */
public final class WaveLogic {
	private WaveLogic() {
	}

	/**
	 * The attack directions active for the given wave. Never returns an empty
	 * list: wave 1 (and anything below the first unlock) always yields the
	 * initial single side.
	 */
	public static List<AttackDirection> activeDirections(int wave) {
		List<AttackDirection> result = new ArrayList<>();
		AttackDirection[] all = AttackDirection.values();
		for (int i = 0; i < all.length; i++) {
			if (wave >= GameConfig.DIRECTION_UNLOCK_WAVES[i]) {
				result.add(all[i]);
			}
		}
		if (result.isEmpty()) {
			result.add(all[0]);
		}
		return result;
	}

	/** Number of monsters for the given wave, capped by the configured maximum. */
	public static int monsterCount(int wave) {
		return Math.min(
			GameConfig.BASE_MONSTERS + wave * GameConfig.MONSTERS_PER_WAVE,
			GameConfig.MAX_MONSTERS_PER_WAVE
		);
	}

	/**
	 * Deterministic monster composition for the given wave. The returned list
	 * always has exactly {@link #monsterCount(int)} entries; monster types unlock
	 * progressively and their weights grow with the wave, interleaved so a wave
	 * is not grouped by type.
	 */
	public static List<MonsterType> waveComposition(int wave) {
		int count = monsterCount(wave);
		int effectiveWave = Math.max(1, wave);
		MonsterType[] types = MonsterType.values();

		int[] weights = new int[types.length];
		int totalWeight = 0;
		for (int i = 0; i < types.length; i++) {
			weights[i] = types[i].weightAt(effectiveWave);
			totalWeight += weights[i];
		}

		List<MonsterType> result = new ArrayList<>(count);
		if (totalWeight <= 0) {
			for (int i = 0; i < count; i++) {
				result.add(MonsterType.SPIDER);
			}
			return result;
		}

		// Smooth weighted round-robin: deterministic, proportional and evenly
		// interleaved across the wave.
		int[] scores = new int[types.length];
		for (int slot = 0; slot < count; slot++) {
			int bestIndex = -1;
			int bestScore = Integer.MIN_VALUE;
			for (int i = 0; i < types.length; i++) {
				if (weights[i] <= 0) {
					continue;
				}
				scores[i] += weights[i];
				if (bestIndex < 0 || scores[i] > bestScore) {
					bestIndex = i;
					bestScore = scores[i];
				}
			}
			scores[bestIndex] -= totalWeight;
			result.add(types[bestIndex]);
		}
		return result;
	}

	/** Damage multiplier for the given wave (never below the base amount). */
	public static float damageScale(int wave) {
		return 1.0f + GameConfig.DAMAGE_ESCALATION_STEP * Math.max(0, wave - 1);
	}

	/** Human-readable, locale-neutral listing of directions ("NORTH e EAST"). */
	public static String describeDirections(List<AttackDirection> directions) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < directions.size(); i++) {
			if (i > 0) {
				sb.append(i == directions.size() - 1 ? " e " : ", ");
			}
			sb.append(directions.get(i).name());
		}
		return sb.toString();
	}
}
