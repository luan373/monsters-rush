package com.monstersrush.game.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthBarLogicTest {

	@Test
	void filledSegmentsScaleWithHealth() {
		assertEquals(HealthBarLogic.SEGMENTS, HealthBarLogic.filledSegments(20.0f, 20.0f));
		assertEquals(5, HealthBarLogic.filledSegments(10.0f, 20.0f));
		assertEquals(1, HealthBarLogic.filledSegments(0.1f, 20.0f));
		assertEquals(10, HealthBarLogic.filledSegments(99.0f, 20.0f));
		assertEquals(0, HealthBarLogic.filledSegments(0.0f, 20.0f));
		assertEquals(0, HealthBarLogic.filledSegments(-1.0f, 20.0f));
		assertEquals(0, HealthBarLogic.filledSegments(10.0f, 0.0f));
	}

	@Test
	void colorCodeChangesWithHealthRatio() {
		assertEquals("§a", HealthBarLogic.colorCode(13.0f, 20.0f));
		assertEquals("§e", HealthBarLogic.colorCode(12.0f, 20.0f));
		assertEquals("§e", HealthBarLogic.colorCode(7.0f, 20.0f));
		assertEquals("§c", HealthBarLogic.colorCode(6.0f, 20.0f));
		assertEquals("§c", HealthBarLogic.colorCode(0.0f, 20.0f));
	}
}
