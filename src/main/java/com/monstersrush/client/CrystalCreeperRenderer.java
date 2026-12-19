package com.monstersrush.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.monstersrush.entity.CrystalCreeperEntity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CreeperPowerLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Client-only renderer for {@link CrystalCreeperEntity}. Replicates the vanilla
 * creeper renderer (swelling animation) but typed for our custom entity, since
 * {@code CreeperRenderer} is hardwired to the vanilla {@code Creeper} type.
 */
@Environment(EnvType.CLIENT)
public class CrystalCreeperRenderer extends MobRenderer<CrystalCreeperEntity, CreeperRenderState, CreeperModel> {
	private static final Identifier CREEPER_LOCATION = Identifier.withDefaultNamespace("textures/entity/creeper/creeper.png");

	public CrystalCreeperRenderer(EntityRendererProvider.Context context) {
		super(context, new CreeperModel(context.bakeLayer(ModelLayers.CREEPER)), 0.5F);
		this.addLayer(new CreeperPowerLayer(this, context.getModelSet()));
	}

	@Override
	protected void scale(CreeperRenderState state, PoseStack poseStack) {
		float g = state.swelling;
		float wobble = 1.0F + Mth.sin(g * 100.0F) * g * 0.01F;
		g = Math.clamp(g, 0.0F, 1.0F);
		g *= g;
		g *= g;
		float s = (1.0F + g * 0.4F) * wobble;
		float hs = (1.0F + g * 0.1F) / wobble;
		poseStack.scale(s, hs, s);
	}

	@Override
	protected float getWhiteOverlayProgress(CreeperRenderState state) {
		float step = state.swelling;
		return (int) (step * 10.0F) % 2 == 0 ? 0.0F : Math.clamp(step, 0.5F, 1.0F);
	}

	@Override
	public Identifier getTextureLocation(CreeperRenderState state) {
		return CREEPER_LOCATION;
	}

	@Override
	public CreeperRenderState createRenderState() {
		return new CreeperRenderState();
	}

	@Override
	public void extractRenderState(CrystalCreeperEntity entity, CreeperRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.swelling = entity.getSwelling(partialTicks);
		state.isPowered = entity.isPowered();
	}
}
