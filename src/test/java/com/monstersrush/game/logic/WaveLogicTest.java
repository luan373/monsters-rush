package com.monstersrush.game.logic;

import com.monstersrush.game.AttackDirection;
import com.monstersrush.game.GameConfig;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaveLogicTest {

	@Test
	void firstWaveUsesSingleDirection() {
		assertEquals(List.of(AttackDirection.NORTH), WaveLogic.activeDirections(1));
	}

	@Test
	void directionsUnlockProgressively() {
		assertEquals(List.of(AttackDirection.NORTH), WaveLogic.activeDirections(2));
		assertEquals(List.of(AttackDirection.NORTH, AttackDirection.EAST), WaveLogic.activeDirections(3));
		assertEquals(List.of(AttackDirection.NORTH, AttackDirection.EAST), WaveLogic.activeDirections(4));
		assertEquals(List.of(AttackDirection.NORTH, AttackDirection.EAST, AttackDirection.SOUTH), WaveLogic.activeDirections(5));
		assertEquals(List.of(AttackDirection.NORTH, AttackDirection.EAST, AttackDirection.SOUTH, AttackDirection.WEST), WaveLogic.activeDirections(7));
		assertEquals(List.of(AttackDirection.NORTH, AttackDirection.EAST, AttackDirection.SOUTH, AttackDirection.WEST), WaveLogic.activeDirections(8));
	}

	@Test
	void activeDirectionsNeverEmpty() {
		for (int wave = -3; wave <= 12; wave++) {
			assertFalse(WaveLogic.activeDirections(wave).isEmpty(), "wave " + wave + " must never be empty");
		}
	}

	@Test
	void monsterCountScalesAndClamps() {
		assertEquals(GameConfig.BASE_MONSTERS + 2, WaveLogic.monsterCount(1));
		assertEquals(GameConfig.BASE_MONSTERS + 4, WaveLogic.monsterCount(2));
		assertEquals(GameConfig.MAX_MONSTERS_PER_WAVE, WaveLogic.monsterCount(100));
	}

	@Test
	void monsterCountNeverExceedsCap() {
		for (int wave = 0; wave <= 200; wave++) {
			assertTrue(WaveLogic.monsterCount(wave) <= GameConfig.MAX_MONSTERS_PER_WAVE);
			assertTrue(WaveLogic.monsterCount(wave) > 0);
		}
	}

	@Test
	void damageScaleIncreasesWithWave() {
		assertEquals(1.0f, WaveLogic.damageScale(1), 0.0001f);
		assertEquals(1.05f, WaveLogic.damageScale(2), 0.0001f);
		assertEquals(1.10f, WaveLogic.damageScale(3), 0.0001f);
	}

	@Test
	void describeDirectionsFormatsList() {
		assertEquals("NORTH", WaveLogic.describeDirections(List.of(AttackDirection.NORTH)));
		assertEquals("NORTH e EAST", WaveLogic.describeDirections(List.of(AttackDirection.NORTH, AttackDirection.EAST)));
		assertEquals("NORTH, EAST e SOUTH", WaveLogic.describeDirections(
			List.of(AttackDirection.NORTH, AttackDirection.EAST, AttackDirection.SOUTH)));
	}
}
