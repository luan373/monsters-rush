package com.monstersrush.entity.ai;

import com.monstersrush.entity.CrystalAttacker;
import com.monstersrush.game.GameConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Flying counterpart of {@link MoveToCrystalGoal}: drives a Mob's move control
 * (e.g. a Vex) toward a point just above the Crystal and attacks once in range.
 * It ignores ground pathfinding and therefore barricades.
 */
public class FlyToCrystalGoal extends Goal {
	private final Mob mob;
	private final CrystalAttacker attacker;
	private int recalcCooldown;

	public FlyToCrystalGoal(Mob mob, CrystalAttacker attacker) {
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
		this.recalcCooldown = 0;
	}

	@Override
	public void stop() {
		this.mob.getMoveControl().setWait();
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
			mob.getMoveControl().setWait();
			return;
		}
		if (--recalcCooldown <= 0) {
			this.recalcCooldown = 10;
			// Aim just above the Crystal block so the flyer hovers next to it
			// instead of trying to enter the solid block.
			this.mob.getMoveControl().setWantedPosition(cx, target.getY() + 1.5, cz, GameConfig.VEX_MOVE_SPEED);
		}
	}
}
