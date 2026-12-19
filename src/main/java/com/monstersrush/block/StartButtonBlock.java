package com.monstersrush.block;

import com.monstersrush.game.GameConfig;
import com.monstersrush.game.GameManager;
import com.monstersrush.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A button that starts the match when pressed, looking for the nearest
 * Crystal around it (see {@link GameConfig#ARENA_CRYSTAL_SEARCH_RADIUS}).
 */
public class StartButtonBlock extends Block {
	public StartButtonBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		return activate(level, pos, player);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		return activate(level, pos, player);
	}

	private InteractionResult activate(Level level, BlockPos pos, Player player) {
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		ServerLevel serverLevel = (ServerLevel) level;
		BlockPos crystal = findCrystal(serverLevel, pos);
		if (crystal == null) {
			player.sendSystemMessage(Component.literal("§cNenhum cristal encontrado por perto!"));
			return InteractionResult.FAIL;
		}
		GameManager manager = GameManager.getInstance();
		if (manager != null && manager.startGame(crystal)) {
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.FAIL;
	}

	private BlockPos findCrystal(ServerLevel level, BlockPos center) {
		int radius = GameConfig.ARENA_CRYSTAL_SEARCH_RADIUS;
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					BlockPos pos = center.offset(dx, dy, dz);
					if (level.getBlockState(pos).getBlock() == ModBlocks.CRYSTAL) {
						return pos;
					}
				}
			}
		}
		return null;
	}
}
