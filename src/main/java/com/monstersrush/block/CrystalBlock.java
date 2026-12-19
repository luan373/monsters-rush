package com.monstersrush.block;

import com.monstersrush.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Crystal block that players must defend.
 * Its health is stored in a {@link CrystalBlockEntity}.
 */
public class CrystalBlock extends Block implements EntityBlock {
	public CrystalBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return ModBlockEntities.CRYSTAL_BLOCK_ENTITY.create(pos, state);
	}
}
