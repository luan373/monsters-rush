package com.monstersrush.client;

import com.monstersrush.entity.CrystalVexEntity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.vex.VexModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.VexRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/**
 * Client-only renderer for {@link CrystalVexEntity}, replicating the vanilla
 * vex look (charging texture and full-bright light) typed for our custom entity.
 */
@Environment(EnvType.CLIENT)
public class CrystalVexRenderer extends MobRenderer<CrystalVexEntity, VexRenderState, VexModel> {
	private static final Identifier VEX_LOCATION = Identifier.withDefaultNamespace("textures/entity/illager/vex.png");
	private static final Identifier VEX_CHARGING_LOCATION = Identifier.withDefaultNamespace("textures/entity/illager/vex_charging.png");

	public CrystalVexRenderer(EntityRendererProvider.Context context) {
		super(context, new VexModel(context.bakeLayer(ModelLayers.VEX)), 0.3F);
		this.addLayer(new ItemInHandLayer<>(this));
	}

	@Override
	protected int getBlockLightLevel(CrystalVexEntity entity, BlockPos pos) {
		return 15;
	}

	@Override
	public Identifier getTextureLocation(VexRenderState state) {
		return state.isCharging ? VEX_CHARGING_LOCATION : VEX_LOCATION;
	}

	@Override
	public VexRenderState createRenderState() {
		return new VexRenderState();
	}

	@Override
	public void extractRenderState(CrystalVexEntity entity, VexRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTicks);
		state.isCharging = entity.isCharging();
	}
}
