package com.monstersrush.event;

import com.monstersrush.game.GameConfig;
import com.monstersrush.registry.ModBlocks;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cancels block breaking by survival/adventure players inside any Crystal's
 * protected floor zone (the 7×7 floor centered on the Crystal).
 *
 * <p>Creative players are exempt (that is the map-setup mode), and spectators
 * cannot break blocks anyway. Explosions and other non-player destruction are
 * intentionally out of scope for this phase.</p>
 */
public final class ProtectionHandler {
	private ProtectionHandler() {
	}

	public static void register() {
		PlayerBlockBreakEvents.BEFORE.register(ProtectionHandler::onBlockBreak);
	}

	private static boolean onBlockBreak(Level world, Player player, BlockPos pos, BlockState state,
			net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
		if (isExempt(player)) {
			return true;
		}
		// The Crystal itself is already unbreakable (strength -1); only the floor
		// around it needs the extra guard.
		if (state.getBlock() == ModBlocks.CRYSTAL) {
			return true;
		}
		if (isInsideProtectedZone(world, pos)) {
			player.sendSystemMessage(Component.literal(
				"§cEste bloco está na zona protegida do Cristal (7×7 no chão) e não pode ser quebrado."));
			return false;
		}
		return true;
	}

	/** Creative is the setup mode; spectators cannot break blocks anyway. */
	private static boolean isExempt(Player player) {
		return player.getAbilities().instabuild || player.isSpectator();
	}

	/**
	 * Scans for a Crystal one block above the queried Y level (the Crystal rests
	 * on top of the floor it protects) within the protected radius. The scan is
	 * bounded to a tiny 7×7 area, so it is cheap even on every break attempt.
	 */
	public static boolean isInsideProtectedZone(Level world, BlockPos pos) {
		int radius = GameConfig.PROTECTED_ZONE_RADIUS;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				cursor.set(pos.getX() + dx, pos.getY() + 1, pos.getZ() + dz);
				if (world.getBlockState(cursor).getBlock() == ModBlocks.CRYSTAL) {
					return true;
				}
			}
		}
		return false;
	}
}
