package com.monstersrush.game.logic;

import net.minecraft.core.BlockPos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProtectionZoneTest {

	// The Crystal sits on top of the floor: Crystal at Y=64, protected floor at Y=63.
	private static final BlockPos CRYSTAL = new BlockPos(100, 64, 100);
	private static final BlockPos FLOOR_CENTER = new BlockPos(100, 63, 100);
	private static final int RADIUS = 3;

	@Test
	void floorUnderCrystalIsProtected() {
		assertTrue(ProtectionZone.isProtected(CRYSTAL, FLOOR_CENTER, RADIUS));
	}

	@Test
	void cornerOfFloorZoneIsProtected() {
		assertTrue(ProtectionZone.isProtected(CRYSTAL, new BlockPos(103, 63, 103), RADIUS));
	}

	@Test
	void edgeOfFloorZoneIsProtected() {
		assertTrue(ProtectionZone.isProtected(CRYSTAL, new BlockPos(97, 63, 100), RADIUS));
	}

	@Test
	void diagonalInsideIsProtected() {
		assertTrue(ProtectionZone.isProtected(CRYSTAL, new BlockPos(102, 63, 101), RADIUS));
	}

	@Test
	void outsideRadiusIsNotProtected() {
		assertFalse(ProtectionZone.isProtected(CRYSTAL, new BlockPos(104, 63, 100), RADIUS));
	}

	@Test
	void crystalLevelIsNotProtected() {
		// Blocks at the Crystal's own Y (barricades built next to it) stay breakable.
		assertFalse(ProtectionZone.isProtected(CRYSTAL, new BlockPos(100, 64, 100), RADIUS));
		assertFalse(ProtectionZone.isProtected(CRYSTAL, new BlockPos(101, 64, 100), RADIUS));
	}

	@Test
	void blockAboveFloorIsNotProtected() {
		// Same X/Z as the Crystal but two blocks up (a barricade) stays breakable.
		assertFalse(ProtectionZone.isProtected(CRYSTAL, CRYSTAL.above(), RADIUS));
	}

	@Test
	void belowFloorIsNotProtected() {
		// The block under the floor is out of scope.
		assertFalse(ProtectionZone.isProtected(CRYSTAL, new BlockPos(100, 62, 100), RADIUS));
	}

	@Test
	void nullInputsAreNotProtected() {
		assertFalse(ProtectionZone.isProtected(null, CRYSTAL, RADIUS));
		assertFalse(ProtectionZone.isProtected(CRYSTAL, null, RADIUS));
	}
}
