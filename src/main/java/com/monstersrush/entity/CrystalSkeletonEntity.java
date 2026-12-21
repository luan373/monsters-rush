package com.monstersrush.entity;

import com.monstersrush.entity.ai.MoveToCrystalGoal;
import com.monstersrush.game.GameConfig;
import com.monstersrush.game.GameManager;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * A ranged Crystal monster: stops at range and fires shots at the Crystal.
 * It ignores players, never freezes/converts and does not burn in daylight.
 */
public class CrystalSkeletonEntity extends Skeleton implements CrystalAttacker {
	private BlockPos crystalTarget;
	private int shotCooldown;

	public CrystalSkeletonEntity(EntityType<? extends CrystalSkeletonEntity> type, Level level) {
		super(type, level);
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
		this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return AbstractSkeleton.createAttributes()
			.add(Attributes.MAX_HEALTH, GameConfig.SKELETON_MAX_HEALTH)
			.add(Attributes.MOVEMENT_SPEED, GameConfig.SKELETON_MOVE_SPEED)
			.add(Attributes.ATTACK_DAMAGE, GameConfig.SKELETON_SHOT_DAMAGE);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MoveToCrystalGoal(this, this));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.shotCooldown > 0) {
			this.shotCooldown--;
		}
		if (!level().isClientSide()) {
			MonsterHealthBar.update(this);
		}
	}

	@Override
	public boolean canFreeze() {
		return false;
	}

	@Override
	public boolean isShaking() {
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
		return GameConfig.SKELETON_ATTACK_RANGE;
	}

	@Override
	public void attackCrystal() {
		if (this.shotCooldown > 0) {
			return;
		}
		this.shotCooldown = GameConfig.SKELETON_ATTACK_COOLDOWN_TICKS;
		if (!level().isClientSide()) {
			this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F);
			MinecraftServer server = level().getServer();
			GameManager manager = server == null ? null : GameManager.getInstance();
			if (manager != null) {
				manager.damageCrystal(crystalTarget, GameConfig.SKELETON_SHOT_DAMAGE);
			}
		}
	}
}
