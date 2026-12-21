package com.monstersrush.entity;

import com.monstersrush.entity.ai.FlyToCrystalGoal;
import com.monstersrush.game.GameConfig;
import com.monstersrush.game.GameManager;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.level.Level;

/**
 * A flying Crystal monster that ignores barricades and flies straight to the
 * Crystal, attacking on contact. It never targets players.
 */
public class CrystalVexEntity extends Vex implements CrystalAttacker {
	private BlockPos crystalTarget;
	private int attackCooldown;

	public CrystalVexEntity(EntityType<? extends CrystalVexEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Vex.createAttributes()
			.add(Attributes.MAX_HEALTH, GameConfig.VEX_MAX_HEALTH)
			.add(Attributes.ATTACK_DAMAGE, GameConfig.VEX_DAMAGE);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FlyToCrystalGoal(this, this));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.attackCooldown > 0) {
			this.attackCooldown--;
		}
		if (!level().isClientSide()) {
			boolean charging = isWithinAttackRange();
			if (isCharging() != charging) {
				setIsCharging(charging);
			}
			MonsterHealthBar.update(this);
		}
	}

	private boolean isWithinAttackRange() {
		if (crystalTarget == null) {
			return false;
		}
		double cx = crystalTarget.getX() + 0.5;
		double cy = crystalTarget.getY() + 0.5;
		double cz = crystalTarget.getZ() + 0.5;
		double range = getAttackRange();
		return distanceToSqr(cx, cy, cz) <= range * range;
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
		return GameConfig.VEX_ATTACK_RANGE;
	}

	@Override
	public void attackCrystal() {
		if (this.attackCooldown > 0) {
			return;
		}
		this.attackCooldown = GameConfig.VEX_ATTACK_COOLDOWN_TICKS;
		if (!level().isClientSide()) {
			MinecraftServer server = level().getServer();
			GameManager manager = server == null ? null : GameManager.getInstance();
			if (manager != null) {
				manager.damageCrystal(crystalTarget, GameConfig.VEX_DAMAGE);
			}
		}
	}
}
