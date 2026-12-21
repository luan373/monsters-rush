package com.monstersrush.registry;

import com.monstersrush.MonstersRush;
import com.monstersrush.entity.CrystalCreeperEntity;
import com.monstersrush.entity.CrystalSkeletonEntity;
import com.monstersrush.entity.CrystalSpiderEntity;
import com.monstersrush.entity.CrystalVexEntity;
import com.monstersrush.entity.CrystalZombieEntity;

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

	public static final EntityType<CrystalZombieEntity> CRYSTAL_ZOMBIE = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		MonstersRush.id("crystal_zombie"),
		EntityType.Builder.of(CrystalZombieEntity::new, MobCategory.MONSTER)
			.sized(0.6f, 1.95f)
			.build(ResourceKey.create(Registries.ENTITY_TYPE, MonstersRush.id("crystal_zombie")))
	);

	public static final EntityType<CrystalSkeletonEntity> CRYSTAL_SKELETON = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		MonstersRush.id("crystal_skeleton"),
		EntityType.Builder.of(CrystalSkeletonEntity::new, MobCategory.MONSTER)
			.sized(0.6f, 1.99f)
			.build(ResourceKey.create(Registries.ENTITY_TYPE, MonstersRush.id("crystal_skeleton")))
	);

	public static final EntityType<CrystalVexEntity> CRYSTAL_VEX = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		MonstersRush.id("crystal_vex"),
		EntityType.Builder.of(CrystalVexEntity::new, MobCategory.MONSTER)
			.sized(0.4f, 0.8f)
			.build(ResourceKey.create(Registries.ENTITY_TYPE, MonstersRush.id("crystal_vex")))
	);

	public static void register() {
		FabricDefaultAttributeRegistry.register(CRYSTAL_CREEPER, Creeper.createAttributes());
		FabricDefaultAttributeRegistry.register(CRYSTAL_SPIDER, Spider.createAttributes());
		FabricDefaultAttributeRegistry.register(CRYSTAL_ZOMBIE, CrystalZombieEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CRYSTAL_SKELETON, CrystalSkeletonEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CRYSTAL_VEX, CrystalVexEntity.createAttributes());
	}

	private ModEntities() {
	}
}
