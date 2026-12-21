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

	@Test
	void compositionAlwaysMatchesMonsterCount() {
		for (int wave = 0; wave <= 50; wave++) {
			List<MonsterType> composition = WaveLogic.waveComposition(wave);
			assertEquals(WaveLogic.monsterCount(wave), composition.size(), "wave " + wave);
			assertFalse(composition.isEmpty(), "wave " + wave + " must not be empty");
		}
	}

	@Test
	void compositionUnlocksMonsterTypesProgressively() {
		List<MonsterType> wave1 = WaveLogic.waveComposition(1);
		assertEquals(List.of(MonsterType.SPIDER), wave1.stream().distinct().toList());
		assertTrue(wave1.contains(MonsterType.SPIDER));

		List<MonsterType> wave2 = WaveLogic.waveComposition(2);
		assertTrue(wave2.contains(MonsterType.CREEPER));
		assertFalse(wave2.contains(MonsterType.ZOMBIE));
		assertFalse(wave2.contains(MonsterType.SKELETON));
		assertFalse(wave2.contains(MonsterType.VEX));

		List<MonsterType> wave3 = WaveLogic.waveComposition(3);
		assertTrue(wave3.contains(MonsterType.ZOMBIE));
		assertFalse(wave3.contains(MonsterType.SKELETON));
		assertFalse(wave3.contains(MonsterType.VEX));

		List<MonsterType> wave5 = WaveLogic.waveComposition(5);
		assertTrue(wave5.contains(MonsterType.SKELETON));
		assertFalse(wave5.contains(MonsterType.VEX));

		List<MonsterType> wave7 = WaveLogic.waveComposition(7);
		assertTrue(wave7.contains(MonsterType.VEX));
	}

	@Test
	void lateWavesContainAllMonsterTypes() {
		for (int wave = 7; wave <= 30; wave++) {
			List<MonsterType> composition = WaveLogic.waveComposition(wave);
			for (MonsterType type : MonsterType.values()) {
				assertTrue(composition.contains(type), "wave " + wave + " missing " + type);
			}
		}
	}

	@Test
	void compositionIsDeterministic() {
		for (int wave = 1; wave <= 20; wave++) {
			assertEquals(WaveLogic.waveComposition(wave), WaveLogic.waveComposition(wave));
		}
	}

	@Test
	void monsterTypeWeightsOnlyUnlockAtTheirWave() {
		for (MonsterType type : MonsterType.values()) {
			assertEquals(0, type.weightAt(type.unlockWave() - 1));
			assertTrue(type.weightAt(type.unlockWave()) > 0);
			assertTrue(type.weightAt(type.unlockWave() + 3) > type.weightAt(type.unlockWave()));
		}
	}
}
