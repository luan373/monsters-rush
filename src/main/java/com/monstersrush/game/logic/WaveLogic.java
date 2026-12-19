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
