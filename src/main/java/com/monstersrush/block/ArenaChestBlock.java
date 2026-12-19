package com.monstersrush.block;

import com.monstersrush.MonstersRush;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * A single chest that the arena builder places on the map. When placed it is
 * seeded with the arena loot table, so the first time a player opens it they
 * receive the Crystal and the Start Button without needing creative mode.
 *
 * <p>It reuses the vanilla {@code ChestBlockEntity} (and its renderer/GUI), so no
 * custom block entity or renderer is required — only the loot table differs.</p>
 */
public class ArenaChestBlock extends ChestBlock {
	public static final ResourceKey<LootTable> ARENA_CHEST_LOOT =
		ResourceKey.create(Registries.LOOT_TABLE, MonstersRush.id("chests/arena_chest"));

	public ArenaChestBlock(Properties properties) {
		super(() -> BlockEntityTypes.CHEST, SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, properties);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (!level.isClientSide()) {
			BlockEntity blockEntity = level.getBlockEntity(pos);
			if (blockEntity instanceof RandomizableContainerBlockEntity chest) {
				chest.setLootTable(ARENA_CHEST_LOOT);
			}
		}
	}
}
