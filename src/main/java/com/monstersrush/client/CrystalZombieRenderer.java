package com.monstersrush.client;

import com.monstersrush.entity.CrystalZombieEntity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;

/**
 * Client-only renderer for {@link CrystalZombieEntity}, replicating the vanilla
 * zombie look but typed for our custom entity.
 */
@Environment(EnvType.CLIENT)
public class CrystalZombieRenderer extends MobRenderer<CrystalZombieEntity, ZombieRenderState, ZombieModel<ZombieRenderState>> {
	private static final Identifier ZOMBIE_LOCATION = Identifier.withDefaultNamespace("textures/entity/zombie/zombie.png");

	public CrystalZombieRenderer(EntityRendererProvider.Context context) {
		super(context, new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
	}

	@Override
	public Identifier getTextureLocation(ZombieRenderState state) {
		return ZOMBIE_LOCATION;
	}

	@Override
	public ZombieRenderState createRenderState() {
		return new ZombieRenderState();
	}

	@Override
	public void extractRenderState(CrystalZombieEntity entity, ZombieRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isAggressive = entity.isAggressive();
	}
}
