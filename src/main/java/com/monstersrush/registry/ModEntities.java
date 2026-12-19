package com.monstersrush.registry;

import com.monstersrush.MonstersRush;
import com.monstersrush.entity.CrystalCreeperEntity;
import com.monstersrush.entity.CrystalSpiderEntity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.spider.Spider;

/**
 * Registers the mod's entity types and their attribute suppliers.
 */
public final class ModEntities {
	public static final EntityType<CrystalCreeperEntity> CRYSTAL_CREEPER = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		MonstersRush.id("crystal_creeper"),
		EntityType.Builder.of(CrystalCreeperEntity::new, MobCategory.MONSTER)
			.sized(0.6f, 1.7f)
			.build(ResourceKey.create(Registries.ENTITY_TYPE, MonstersRush.id("crystal_creeper")))
	);

	public static final EntityType<CrystalSpiderEntity> CRYSTAL_SPIDER = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		MonstersRush.id("crystal_spider"),
		EntityType.Builder.of(CrystalSpiderEntity::new, MobCategory.MONSTER)
			.sized(1.4f, 0.9f)
			.build(ResourceKey.create(Registries.ENTITY_TYPE, MonstersRush.id("crystal_spider")))
	);

	public static void register() {
		FabricDefaultAttributeRegistry.register(CRYSTAL_CREEPER, Creeper.createAttributes());
		FabricDefaultAttributeRegistry.register(CRYSTAL_SPIDER, Spider.createAttributes());
	}

	private ModEntities() {
	}
}
