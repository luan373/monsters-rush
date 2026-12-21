package com.monstersrush.entity;

import com.monstersrush.entity.ai.MoveToCrystalGoal;
import com.monstersrush.game.GameConfig;
import com.monstersrush.game.GameManager;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.level.Level;

/**
 * A Spider that climbs walls (vanilla behavior) and bites the Crystal.
 * High walls are not an absolute defense against it.
 */
public class CrystalSpiderEntity extends Spider implements CrystalAttacker {
	private static final double ATTACK_RANGE = 1.5;

	private BlockPos crystalTarget;
	private int biteCooldown;

	public CrystalSpiderEntity(EntityType<? extends CrystalSpiderEntity> type, Level level) {
		super(type, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new MoveToCrystalGoal(this, this));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.biteCooldown > 0) {
			this.biteCooldown--;
		}
		if (!level().isClientSide()) {
			MonsterHealthBar.update(this);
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
		return ATTACK_RANGE;
	}

	@Override
	public void attackCrystal() {
		if (this.biteCooldown > 0) {
			return;
		}
		this.biteCooldown = GameConfig.SPIDER_ATTACK_COOLDOWN_TICKS;
		if (!level().isClientSide()) {
			MinecraftServer server = level().getServer();
			GameManager manager = server == null ? null : GameManager.getInstance();
			if (manager != null) {
				manager.damageCrystal(crystalTarget, GameConfig.SPIDER_BITE_DAMAGE);
			}
		}
	}
}
