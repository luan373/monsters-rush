package com.monstersrush.entity.ai;

import com.monstersrush.entity.CrystalAttacker;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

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
		// Attack gating stays based on the real distance to the Crystal itself.
		double cx = target.getX() + 0.5;
		double cy = target.getY() + 0.5;
		double cz = target.getZ() + 0.5;
		double range = attacker.getAttackRange();
		if (mob.distanceToSqr(cx, cy, cz) <= range * range) {
			attacker.attackCrystal();
			mob.getNavigation().stop();
			return;
		}
		if (--pathRecalcCooldown <= 0) {
			this.pathRecalcCooldown = 20;
			Vec3 goal = reachableGoal(target);
			this.mob.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.0);
		}
	}

	/**
	 * The Crystal block is solid, so pathing to its own center never yields a
	 * valid destination. Aim instead at the horizontal neighbour closest to the
	 * monster: a standable block right next to the Crystal.
	 */
	private Vec3 reachableGoal(BlockPos crystal) {
		double cx = crystal.getX() + 0.5;
		double cz = crystal.getZ() + 0.5;
		double dx = mob.getX() - cx;
		double dz = mob.getZ() - cz;
		int offX;
		int offZ;
		if (Math.abs(dx) >= Math.abs(dz)) {
			offX = dx >= 0 ? 1 : -1;
			offZ = 0;
		} else {
			offX = 0;
			offZ = dz >= 0 ? 1 : -1;
		}
		return new Vec3(crystal.getX() + offX + 0.5, crystal.getY(), crystal.getZ() + offZ + 0.5);
	}
}
