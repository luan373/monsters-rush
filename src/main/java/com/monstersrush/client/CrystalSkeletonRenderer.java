package com.monstersrush.client;

import com.monstersrush.entity.CrystalSkeletonEntity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

/**
 * Client-only renderer for {@link CrystalSkeletonEntity}, replicating the
 * vanilla skeleton look (including the held bow) typed for our custom entity.
 */
@Environment(EnvType.CLIENT)
public class CrystalSkeletonRenderer extends MobRenderer<CrystalSkeletonEntity, SkeletonRenderState, SkeletonModel<SkeletonRenderState>> {
	private static final Identifier SKELETON_LOCATION = Identifier.withDefaultNamespace("textures/entity/skeleton/skeleton.png");

	public CrystalSkeletonRenderer(EntityRendererProvider.Context context) {
		super(context, new SkeletonModel<>(context.bakeLayer(ModelLayers.SKELETON)), 0.5F);
		this.addLayer(new ItemInHandLayer<>(this));
	}

	@Override
	public Identifier getTextureLocation(SkeletonRenderState state) {
		return SKELETON_LOCATION;
	}

	@Override
	public SkeletonRenderState createRenderState() {
		return new SkeletonRenderState();
	}

	@Override
	public void extractRenderState(CrystalSkeletonEntity entity, SkeletonRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isAggressive = entity.isAggressive();
		state.isShaking = entity.isShaking();
		state.isHoldingBow = entity.getMainHandItem().is(Items.BOW);
	}
}
