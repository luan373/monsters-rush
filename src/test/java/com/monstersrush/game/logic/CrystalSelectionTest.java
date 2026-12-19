package com.monstersrush.game.logic;

import net.minecraft.core.BlockPos;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class CrystalSelectionTest {

	@Test
	void emptyCandidatesResolveToNone() {
		CrystalSelection.Result result = CrystalSelection.select(List.of());
		assertSame(CrystalSelection.Status.NONE, result.status());
		assertNull(result.crystal());
	}

	@Test
	void nullCandidatesResolveToNone() {
		CrystalSelection.Result result = CrystalSelection.select(null);
		assertSame(CrystalSelection.Status.NONE, result.status());
		assertNull(result.crystal());
	}

	@Test
	void singleCandidateIsChosen() {
		BlockPos pos = new BlockPos(10, 64, -5);
		CrystalSelection.Result result = CrystalSelection.select(List.of(pos));
		assertSame(CrystalSelection.Status.FOUND, result.status());
		assertEquals(pos, result.crystal());
	}

	@Test
	void multipleCandidatesAreAmbiguous() {
		BlockPos a = new BlockPos(0, 64, 0);
		BlockPos b = new BlockPos(5, 64, 5);
		CrystalSelection.Result result = CrystalSelection.select(List.of(a, b));
		assertSame(CrystalSelection.Status.AMBIGUOUS, result.status());
		assertNull(result.crystal());
	}
}
