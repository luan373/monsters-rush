package com.monstersrush.registry;

import com.monstersrush.MonstersRush;
import com.monstersrush.block.ArenaChestBlock;
import com.monstersrush.block.CrystalBlock;
import com.monstersrush.block.StartButtonBlock;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Registers every block (and its corresponding item) of the mod.
 */
public final class ModBlocks {
	// The Crystal: fixed, unbreakable by hand or explosion (it only loses HP).
	public static final Block CRYSTAL = Registry.register(
		BuiltInRegistries.BLOCK,
		MonstersRush.id("crystal"),
		new CrystalBlock(BlockBehaviour.Properties.of()
			.setId(ResourceKey.create(Registries.BLOCK, MonstersRush.id("crystal")))
			.strength(-1.0f, 3600000.0f)
			.noOcclusion()
			.lightLevel(state -> 12))
	);
	public static final Item CRYSTAL_ITEM = Registry.register(
		BuiltInRegistries.ITEM,
		MonstersRush.id("crystal"),
		new BlockItem(CRYSTAL, new Item.Properties()
			.setId(ResourceKey.create(Registries.ITEM, MonstersRush.id("crystal")))
			.useBlockDescriptionPrefix())
	);

	// The Start Button: players press it to begin the match.
	public static final Block START_BUTTON = Registry.register(
		BuiltInRegistries.BLOCK,
		MonstersRush.id("start_button"),
		new StartButtonBlock(BlockBehaviour.Properties.of()
			.setId(ResourceKey.create(Registries.BLOCK, MonstersRush.id("start_button")))
			.strength(2.0f)
			.noOcclusion())
	);
	public static final Item START_BUTTON_ITEM = Registry.register(
		BuiltInRegistries.ITEM,
		MonstersRush.id("start_button"),
		new BlockItem(START_BUTTON, new Item.Properties()
			.setId(ResourceKey.create(Registries.ITEM, MonstersRush.id("start_button")))
			.useBlockDescriptionPrefix())
	);

	// The Arena Chest: placed by the builder; on first open it yields the Crystal
	// and the Start Button (data/monstersrush/loot_table/chests/arena_chest.json).
	public static final Block ARENA_CHEST = Registry.register(
		BuiltInRegistries.BLOCK,
		MonstersRush.id("arena_chest"),
		new ArenaChestBlock(BlockBehaviour.Properties.of()
			.setId(ResourceKey.create(Registries.BLOCK, MonstersRush.id("arena_chest")))
			.strength(2.5f))
	);
	public static final Item ARENA_CHEST_ITEM = Registry.register(
		BuiltInRegistries.ITEM,
		MonstersRush.id("arena_chest"),
		new BlockItem(ARENA_CHEST, new Item.Properties()
			.setId(ResourceKey.create(Registries.ITEM, MonstersRush.id("arena_chest")))
			.useBlockDescriptionPrefix())
	);

	public static void register() {
		// Static initializers above already registered everything.
	}

	private ModBlocks() {
	}
}
