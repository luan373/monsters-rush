package com.monstersrush;

import com.monstersrush.client.CrystalCreeperRenderer;
import com.monstersrush.client.CrystalSkeletonRenderer;
import com.monstersrush.client.CrystalVexRenderer;
import com.monstersrush.client.CrystalZombieRenderer;
import com.monstersrush.registry.ModEntities;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.SpiderRenderer;

/**
 * Client-only initialization. Registers entity renderers for the custom
 * monsters so they can be drawn on screen (without this the game crashes with
 * a "renderer is null" exception the moment a monster spawns).
 */
public final class MonstersRushClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CRYSTAL_CREEPER, CrystalCreeperRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CRYSTAL_SPIDER, SpiderRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CRYSTAL_ZOMBIE, CrystalZombieRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CRYSTAL_SKELETON, CrystalSkeletonRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CRYSTAL_VEX, CrystalVexRenderer::new);
	}
}
