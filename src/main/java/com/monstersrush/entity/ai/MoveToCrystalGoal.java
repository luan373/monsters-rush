package com.monstersrush.entity.ai;

import com.monstersrush.entity.CrystalAttacker;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Drives a monster straight to the Crystal and attacks it once in range.
 * The path is recomputed roughly every second so blocked monsters keep
 * pressuring the defense.
 */
public class MoveToCrystalGoal extends Goal {
	private final PathfinderMob mob;
	private final CrystalAttacker attacker;
	private int pathRecalcCooldown;

	public MoveToCrystalGoal(PathfinderMob mob, CrystalAttacker attacker) {
		this.mob = mob;
		this.attacker = attacker;
		this.setFlags(EnumSet.of(Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		return attacker.getCrystalTarget() != null && !mob.isRemoved();
	}

	@Override
	public boolean canContinueToUse() {
		return canUse();
	}

	@Override
	public void start() {
		this.pathRecalcCooldown = 0;
	}

	@Override
	public void stop() {
		this.mob.getNavigation().stop();
	}

	@Override
	public void tick() {
		BlockPos target = attacker.getCrystalTarget();
		if (target == null) {
			return;
		}
		double cx = target.getX() + 0.5;
		double cy = target.getY() + 0.5;
		double cz = target.getZ() + 0.5;
		double range = attacker.getAttackRange();
		if (mob.distanceToSqr(cx, cy, cz) <= range * range) {
			attacker.attackCrystal();
			mob.getNavigation().stop();
		} else if (--pathRecalcCooldown <= 0) {
			this.pathRecalcCooldown = 20;
			this.mob.getNavigation().moveTo(cx, cy, cz, 1.0);
		}
	}
}
