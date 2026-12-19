package com.monstersrush.block;

import com.monstersrush.game.GameManager;
import com.monstersrush.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Crystal block that players must defend.
 * Its health is stored in a {@link CrystalBlockEntity}. Right-clicking reports
 * the current health and the match state, so late-joining players can check the
 * Crystal even if they missed the damage messages.
 */
public class CrystalBlock extends Block implements EntityBlock {
	public CrystalBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return ModBlockEntities.CRYSTAL_BLOCK_ENTITY.create(pos, state);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		return reportStatus(level, pos, player);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		return reportStatus(level, pos, player);
	}

	private InteractionResult reportStatus(Level level, BlockPos pos, Player player) {
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (level.getBlockEntity(pos) instanceof CrystalBlockEntity crystal) {
			player.sendSystemMessage(Component.literal("§bVida do Cristal: " + Math.round(crystal.getHealth()) + "/" + crystal.getMaxHealth()));
		}
		GameManager manager = GameManager.getInstance();
		if (manager != null && manager.isMatchActive()) {
			player.sendSystemMessage(Component.literal("§7Partida em andamento — Onda " + manager.getCurrentWave()));
		}
		return InteractionResult.SUCCESS;
	}
}
