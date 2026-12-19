package com.monstersrush.entity;

import net.minecraft.core.BlockPos;

/**
 * Contract for monsters whose only objective is to reach and destroy the Crystal.
 */
public interface CrystalAttacker {
	/** The Crystal position this monster is heading to. */
	BlockPos getCrystalTarget();

	void setCrystalTarget(BlockPos pos);

	/** Distance (blocks) at which this monster starts attacking the Crystal. */
	double getAttackRange();

	/** Called every tick while within attack range. */
	void attackCrystal();
}
