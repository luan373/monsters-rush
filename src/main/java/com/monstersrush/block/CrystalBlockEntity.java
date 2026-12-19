package com.monstersrush.block;

import com.monstersrush.game.GameConfig;
import com.monstersrush.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Holds the Crystal's current health and persists it with the world.
 */
public class CrystalBlockEntity extends BlockEntity {
	private static final String HEALTH_KEY = "Health";

	private float health;

	public CrystalBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.CRYSTAL_BLOCK_ENTITY, pos, state);
		this.health = GameConfig.CRYSTAL_MAX_HEALTH;
	}

	public float getHealth() {
		return this.health;
	}

	public float getMaxHealth() {
		return GameConfig.CRYSTAL_MAX_HEALTH;
	}

	/** Restores health to maximum (used when a new match begins). */
	public void resetHealth() {
		this.health = GameConfig.CRYSTAL_MAX_HEALTH;
		this.setChanged();
	}

	/** Reduces health, clamped to the [0, max] interval. */
	public void damage(float amount) {
		this.health = Math.max(0.0f, Math.min(GameConfig.CRYSTAL_MAX_HEALTH, this.health - amount));
		this.setChanged();
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		this.health = input.getFloatOr(HEALTH_KEY, GameConfig.CRYSTAL_MAX_HEALTH);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		output.putFloat(HEALTH_KEY, this.health);
	}
}
