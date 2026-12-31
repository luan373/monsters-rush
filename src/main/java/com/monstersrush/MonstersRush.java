package com.monstersrush;

import com.monstersrush.event.ProtectionHandler;
import com.monstersrush.game.GameManager;
import com.monstersrush.loot.ModLootTables;
import com.monstersrush.registry.ModBlockEntities;
import com.monstersrush.registry.ModBlocks;
import com.monstersrush.registry.ModEntities;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MonstersRush implements ModInitializer {
	public static final String MOD_ID = "monstersrush";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModBlocks.register();
		ModBlockEntities.register();
		ModEntities.register();
		ModLootTables.register();
		ProtectionHandler.register();

		// Make the Crystal, Start Button and Arena Chest obtainable from the Building Blocks tab.
		CreativeModeTabEvents.modifyOutputEvent(
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("building_blocks"))
		).register(output -> {
			output.accept(new ItemStack(ModBlocks.CRYSTAL_ITEM), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
			output.accept(new ItemStack(ModBlocks.START_BUTTON_ITEM), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
			output.accept(new ItemStack(ModBlocks.ARENA_CHEST_ITEM), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		});

		// Server-authoritative game state lifecycle.
		ServerLifecycleEvents.SERVER_STARTED.register(GameManager::onServerStarted);
		ServerLifecycleEvents.SERVER_STOPPING.register(GameManager::onServerStopping);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			GameManager manager = GameManager.getInstance();
			if (manager != null) {
				manager.tick();
			}
		});

		LOGGER.info("Monsters Rush initialized.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
