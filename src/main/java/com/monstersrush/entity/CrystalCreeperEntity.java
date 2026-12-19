package com.monstersrush.entity;

import com.monstersrush.entity.ai.MoveToCrystalGoal;
import com.monstersrush.game.GameConfig;
import com.monstersrush.game.GameManager;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

/**
 * A Creeper that ignores players and heads for the Crystal.
 * When close it lights its fuse; the resulting explosion breaches
 * barricades (vanilla block resistance applies) and damages the Crystal.
 */
public class CrystalCreeperEntity extends Creeper implements CrystalAttacker {
	private BlockPos crystalTarget;

	public CrystalCreeperEntity(EntityType<? extends CrystalCreeperEntity> type, Level level) {
		super(type, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new MoveToCrystalGoal(this, this));
	}

	@Override
	public void tick() {
		if (!level().isClientSide() && crystalTarget != null && !isIgnited()) {
			double cx = crystalTarget.getX() + 0.5;
			double cy = crystalTarget.getY() + 0.5;
			double cz = crystalTarget.getZ() + 0.5;
			if (distanceToSqr(cx, cy, cz) <= GameConfig.CREEPER_FUSE_RANGE * GameConfig.CREEPER_FUSE_RANGE) {
				ignite();
			}
		}

		boolean wasIgnited = isIgnited();
		super.tick();

		// The vanilla explosion discards the entity; detect that moment.
		if (wasIgnited && isRemoved() && crystalTarget != null && !level().isClientSide()) {
			MinecraftServer server = level().getServer();
			GameManager manager = server == null ? null : GameManager.getInstance();
			if (manager != null) {
				manager.damageCrystal(crystalTarget, GameConfig.CREEPER_EXPLOSION_DAMAGE);
			}
		}
	}

	@Override
	public BlockPos getCrystalTarget() {
		return crystalTarget;
	}

	@Override
	public void setCrystalTarget(BlockPos pos) {
		this.crystalTarget = pos;
	}

	@Override
	public double getAttackRange() {
		return GameConfig.CREEPER_FUSE_RANGE;
	}

	@Override
	public void attackCrystal() {
		if (!isIgnited()) {
			ignite();
		}
	}
}
