package com.monstersrush.mixin;

import java.util.List;

import com.monstersrush.event.ProtectionHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ServerExplosion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents explosions (e.g. Creepers) from destroying the blocks inside any
 * Crystal's protected 7×7 floor zone. The Crystal itself is already explosion
 * proof (huge blast resistance), but the floor around it needs the same guard.
 *
 * <p>We filter the exploded-position list right before blocks are interacted
 * with, so the Crystal still takes its custom damage (via
 * {@code CrystalCreeperEntity#onCreeperExploded}) while the surrounding floor
 * survives.</p>
 */
@Mixin(ServerExplosion.class)
public abstract class ExplosionProtectionMixin {
	@Inject(method = "interactWithBlocks", at = @At("HEAD"))
	private void monstersrush$filterProtectedBlocks(List<BlockPos> positions, CallbackInfo ci) {
		ServerLevel level = ((Explosion) (Object) this).level();
		positions.removeIf(pos -> ProtectionHandler.isInsideProtectedZone(level, pos));
	}
}
