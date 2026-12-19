package com.monstersrush.game.logic;

import net.minecraft.core.BlockPos;

import java.util.List;

/**
 * Predictable Crystal resolution for the start button.
 *
 * <p>An arena must resolve to exactly one Crystal. Zero candidates is an error;
 * more than one candidate is ambiguous and also rejected, so the button can
 * never silently pick the wrong Crystal.</p>
 */
public final class CrystalSelection {
	public enum Status {
		/** No Crystal found in range. */
		NONE,
		/** Exactly one Crystal found. */
		FOUND,
		/** More than one Crystal found in range. */
		AMBIGUOUS
	}

	/** Result of a selection: a status plus the chosen Crystal when {@code FOUND}. */
	public record Result(Status status, BlockPos crystal) {
		public static Result none() {
			return new Result(Status.NONE, null);
		}

		public static Result found(BlockPos crystal) {
			return new Result(Status.FOUND, crystal);
		}

		public static Result ambiguous() {
			return new Result(Status.AMBIGUOUS, null);
		}
	}

	private CrystalSelection() {
	}

	/**
	 * Resolves an arena Crystal from the candidates found within range.
	 *
	 * @param candidates all Crystal positions found by the world scan
	 * @return {@code NONE} for an empty list, {@code AMBIGUOUS} for more than one,
	 *         or {@code FOUND} carrying the single candidate
	 */
	public static Result select(List<BlockPos> candidates) {
		if (candidates == null || candidates.isEmpty()) {
			return Result.none();
		}
		if (candidates.size() > 1) {
			return Result.ambiguous();
		}
		return Result.found(candidates.get(0));
	}
}
