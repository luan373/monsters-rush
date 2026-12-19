package com.monstersrush.registry;

import com.monstersrush.MonstersRush;
import com.monstersrush.block.CrystalBlockEntity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;

/**
 * Registers block entity types.
 */
public final class ModBlockEntities {
	public static final BlockEntityType<CrystalBlockEntity> CRYSTAL_BLOCK_ENTITY = Registry.register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE,
		MonstersRush.id("crystal_block_entity"),
		new BlockEntityType<>(CrystalBlockEntity::new, Set.of(ModBlocks.CRYSTAL))
	);

	public static void register() {
		// Static initializer above already registered the type.
	}

	private ModBlockEntities() {
	}
}
