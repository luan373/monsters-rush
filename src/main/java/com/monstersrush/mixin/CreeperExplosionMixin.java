package com.monstersrush.mixin;

import com.monstersrush.entity.CrystalCreeperEntity;

import net.minecraft.world.entity.monster.Creeper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks the exact moment a Creeper actually explodes so that Crystal damage is
 * only attributed when the explosion really happens — never merely because the
 * entity was removed or killed while its fuse was lit.
 */
@Mixin(Creeper.class)
public abstract class CreeperExplosionMixin {
	@Inject(method = "explodeCreeper", at = @At("HEAD"))
	private void monstersrush$onExplode(CallbackInfo ci) {
		if ((Object) this instanceof CrystalCreeperEntity creeper) {
			creeper.onCreeperExploded();
		}
	}
}
