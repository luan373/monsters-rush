package com.monstersrush.entity;

import com.monstersrush.entity.ai.MoveToCrystalGoal;
import com.monstersrush.game.GameConfig;
import com.monstersrush.game.GameManager;
import com.monstersrush.game.logic.ExplosionLogic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

/**
 * A Creeper that ignores players and heads for the Crystal.
 * When close it lights its fuse; the resulting vanilla explosion breaches
 * barricades (vanilla block resistance applies) and damages the Crystal.
 *
 * <p>Crystal damage is applied only when the explosion actually happens (hooked
 * via {@code CreeperExplosionMixin}) and only when the Crystal is still within
 * blast range — never merely because the Creeper was removed or killed.</p>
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
		super.tick();
		if (!level().isClientSide() && crystalTarget != null && !isIgnited()) {
			double cx = crystalTarget.getX() + 0.5;
			double cy = crystalTarget.getY() + 0.5;
			double cz = crystalTarget.getZ() + 0.5;
			if (distanceToSqr(cx, cy, cz) <= GameConfig.CREEPER_FUSE_RANGE * GameConfig.CREEPER_FUSE_RANGE) {
				ignite();
			}
		}
		if (!level().isClientSide()) {
			MonsterHealthBar.update(this);
		}
	}

	/**
	 * Invoked by the explosion mixin at the exact moment this Creeper explodes.
	 * Applies damage to the Crystal only when it is still within blast range.
	 */
	public void onCreeperExploded() {
		if (level().isClientSide() || crystalTarget == null) {
			return;
		}
		double cx = crystalTarget.getX() + 0.5;
		double cy = crystalTarget.getY() + 0.5;
		double cz = crystalTarget.getZ() + 0.5;
		if (!ExplosionLogic.inRange(distanceToSqr(cx, cy, cz), GameConfig.CREEPER_EXPLOSION_RADIUS)) {
			return;
		}
		GameManager manager = level().getServer() == null ? null : GameManager.getInstance();
		if (manager != null) {
			manager.damageCrystal(crystalTarget, GameConfig.CREEPER_EXPLOSION_DAMAGE);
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
