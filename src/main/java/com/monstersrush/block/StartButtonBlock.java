package com.monstersrush.block;

import com.monstersrush.game.GameConfig;
import com.monstersrush.game.GameManager;
import com.monstersrush.game.GamePhase;
import com.monstersrush.game.logic.CrystalSelection;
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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

/**
 * A button that starts the match when pressed. It resolves the arena Crystal
 * predictably: exactly one Crystal within range, otherwise a clear error
 * (none, or more than one ambiguous candidate).
 */
public class StartButtonBlock extends Block {
	/** {@code true} while a match is running — the button turns red. */
	public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
	/** {@code true} briefly after being pressed — the cap sinks down. */
	public static final BooleanProperty POWERED = BooleanProperty.create("powered");
	/** Ticks the button stays visually pressed before springing back. */
	private static final int PRESS_TICKS = 20;

	public StartButtonBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false).setValue(POWERED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ACTIVE, POWERED);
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
		press(serverLevel, pos);

		CrystalSelection.Result result = CrystalSelection.select(findCrystals(serverLevel, pos));
		switch (result.status()) {
			case NONE -> {
				player.sendSystemMessage(Component.literal("§cNenhum Cristal encontrado num raio de " + GameConfig.ARENA_CRYSTAL_SEARCH_RADIUS + " blocos!"));
				return InteractionResult.FAIL;
			}
			case AMBIGUOUS -> {
				player.sendSystemMessage(Component.literal("§cMúltiplos Cristais encontrados! Deixe apenas um Cristal num raio de " + GameConfig.ARENA_CRYSTAL_SEARCH_RADIUS + " blocos."));
				return InteractionResult.FAIL;
			}
			case FOUND -> {
				GameManager manager = GameManager.getInstance();
				if (manager == null) {
					return InteractionResult.FAIL;
				}
				if (manager.getPhase() != GamePhase.IDLE && manager.getPhase() != GamePhase.ENDED) {
					player.sendSystemMessage(Component.literal("§cJá existe uma partida em andamento!"));
					return InteractionResult.FAIL;
				}
				if (manager.startGame(serverLevel, result.crystal(), pos)) {
					serverLevel.setBlock(pos, serverLevel.getBlockState(pos).setValue(ACTIVE, true), Block.UPDATE_ALL);
					return InteractionResult.SUCCESS;
				}
				player.sendSystemMessage(Component.literal("§cNão foi possível iniciar a partida (Cristal inválido)."));
				return InteractionResult.FAIL;
			}
		}
		return InteractionResult.FAIL;
	}

	/** Sinks the button cap and schedules it to spring back. */
	private void press(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (state.getValue(POWERED)) {
			return;
		}
		level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_ALL);
		level.scheduleTick(pos, this, PRESS_TICKS);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getValue(POWERED)) {
			level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_ALL);
		}
	}

	private List<BlockPos> findCrystals(ServerLevel level, BlockPos center) {
		List<BlockPos> result = new ArrayList<>();
		int radius = GameConfig.ARENA_CRYSTAL_SEARCH_RADIUS;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
					if (level.getBlockState(cursor).getBlock() == ModBlocks.CRYSTAL) {
						result.add(cursor.immutable());
					}
				}
			}
		}
		return result;
	}
}
