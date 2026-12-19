package com.monstersrush.loot;

import com.monstersrush.registry.ModBlocks;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * Injects the Crystal and the Start Button into a curated set of vanilla chest
 * loot tables, so both are obtainable in survival without the creative tab.
 *
 * <p>Each targeted chest gets one extra pool that usually rolls nothing and
 * occasionally yields a Crystal or a Start Button. The initial weights are
 * placeholders; balancing is out of scope for this phase.</p>
 */
public final class ModLootTables {
	private ModLootTables() {
	}

	/**
	 * Vanilla chest loot table paths (in the "minecraft" namespace) that may also
	 * yield the Crystal or the Start Button.
	 */
	private static final String[] CHESTS = {
		"chests/simple_dungeon",
		"chests/abandoned_mineshaft",
		"chests/desert_pyramid",
		"chests/jungle_temple",
		"chests/stronghold_corridor",
		"chests/stronghold_crossing",
		"chests/woodland_mansion",
		"chests/pillager_outpost",
		"chests/ancient_city",
		"chests/buried_treasure"
	};

	public static void register() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (source != LootTableSource.VANILLA || !isTargetChest(key)) {
				return;
			}
			tableBuilder.withPool(LootPool.lootPool()
				.setRolls(ContextIntProviders.exactly(1))
				.add(EmptyLootItem.emptyItem().setWeight(8))
				.add(LootItem.lootTableItem(ModBlocks.CRYSTAL_ITEM).setWeight(1))
				.add(LootItem.lootTableItem(ModBlocks.START_BUTTON_ITEM).setWeight(1)));
		});
	}

	private static boolean isTargetChest(ResourceKey<LootTable> key) {
		if (key == null || !"minecraft".equals(key.identifier().getNamespace())) {
			return false;
		}
		String path = key.identifier().getPath();
		for (String chest : CHESTS) {
			if (chest.equals(path)) {
				return true;
			}
		}
		return false;
	}
}
