package com.monstersrush.game.logic;

import net.minecraft.core.BlockPos;

/**
 * Pure geometry helper for the Crystal's protected floor zone.
 *
 * <p>The protected area is a horizontal square of side {@code radius * 2 + 1}
 * centered on the Crystal, on the same Y level (the floor the Crystal stands
 * on). Blocks above or below that layer are <em>not</em> protected, so barricades
 * built on top of the floor remain breakable.</p>
 */
public final class ProtectionZone {
	private ProtectionZone() {
	}

	/**
	 * Returns true when {@code pos} sits inside the Crystal's protected floor
	 * zone: within {@code radius} blocks in X and Z, and at exactly the same Y.
	 *
	 * @param crystal the Crystal block position (center of the zone)
	 * @param pos     the block position being tested
	 * @param radius  the horizontal radius of the zone
	 */
	public static boolean isProtected(BlockPos crystal, BlockPos pos, int radius) {
		if (crystal == null || pos == null || radius < 0) {
			return false;
		}
		int dx = Math.abs(pos.getX() - crystal.getX());
		int dz = Math.abs(pos.getZ() - crystal.getZ());
		return dx <= radius && dz <= radius && pos.getY() == crystal.getY();
	}
}
