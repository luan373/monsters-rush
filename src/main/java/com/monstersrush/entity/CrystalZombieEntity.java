package com.monstersrush.entity;

import com.monstersrush.entity.ai.MoveToCrystalGoal;
import com.monstersrush.game.GameConfig;
import com.monstersrush.game.GameManager;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;

/**
 * A slow, tanky Zombie that ignores players and marches to the Crystal for a
 * heavy bite. It does not burn in daylight nor convert to a Drowned/Stray.
 */
public class CrystalZombieEntity extends Zombie implements CrystalAttacker {
	private static final double ATTACK_RANGE = 1.5;

	private BlockPos crystalTarget;
	private int biteCooldown;

	public CrystalZombieEntity(EntityType<? extends CrystalZombieEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, GameConfig.ZOMBIE_MAX_HEALTH)
			.add(Attributes.MOVEMENT_SPEED, GameConfig.ZOMBIE_MOVE_SPEED)
			.add(Attributes.ATTACK_DAMAGE, GameConfig.ZOMBIE_BITE_DAMAGE);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MoveToCrystalGoal(this, this));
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
	protected boolean isSunSensitive() {
		return false;
	}

	@Override
	protected boolean convertsInWater() {
		return false;
	}

	@Override
	protected boolean convertsWhenFreezing() {
		return false;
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
		this.biteCooldown = GameConfig.ZOMBIE_ATTACK_COOLDOWN_TICKS;
		if (!level().isClientSide()) {
			MinecraftServer server = level().getServer();
			GameManager manager = server == null ? null : GameManager.getInstance();
			if (manager != null) {
				manager.damageCrystal(crystalTarget, GameConfig.ZOMBIE_BITE_DAMAGE);
			}
		}
	}
}
