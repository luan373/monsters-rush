package com.monstersrush.game.logic;

import net.minecraft.core.BlockPos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProtectionZoneTest {

	private static final BlockPos CRYSTAL = new BlockPos(100, 64, 100);
	private static final int RADIUS = 3;

	@Test
	void centerIsProtected() {
		assertTrue(ProtectionZone.isProtected(CRYSTAL, CRYSTAL, RADIUS));
	}

	@Test
	void cornerOfZoneIsProtected() {
		assertTrue(ProtectionZone.isProtected(CRYSTAL, new BlockPos(103, 64, 103), RADIUS));
	}

	@Test
	void edgeOfZoneIsProtected() {
		assertTrue(ProtectionZone.isProtected(CRYSTAL, new BlockPos(97, 64, 100), RADIUS));
	}

	@Test
	void diagonalInsideIsProtected() {
		assertTrue(ProtectionZone.isProtected(CRYSTAL, new BlockPos(102, 64, 101), RADIUS));
	}

	@Test
	void outsideRadiusIsNotProtected() {
		assertFalse(ProtectionZone.isProtected(CRYSTAL, new BlockPos(104, 64, 100), RADIUS));
	}

	@Test
	void differentYIsNotProtected() {
		assertFalse(ProtectionZone.isProtected(CRYSTAL, new BlockPos(100, 65, 100), RADIUS));
		assertFalse(ProtectionZone.isProtected(CRYSTAL, new BlockPos(100, 63, 100), RADIUS));
	}

	@Test
	void blockAboveFloorIsNotProtected() {
		// Same X/Z as the Crystal but one block up (a barricade) stays breakable.
		assertFalse(ProtectionZone.isProtected(CRYSTAL, CRYSTAL.above(), RADIUS));
	}

	@Test
	void nullInputsAreNotProtected() {
		assertFalse(ProtectionZone.isProtected(null, CRYSTAL, RADIUS));
		assertFalse(ProtectionZone.isProtected(CRYSTAL, null, RADIUS));
	}
}
