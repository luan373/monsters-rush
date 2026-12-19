package com.monstersrush.game.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplosionLogicTest {

	@Test
	void exactlyAtRadiusIsInRange() {
		assertTrue(ExplosionLogic.inRange(16.0, 4.0)); // 4^2
		assertTrue(ExplosionLogic.inRange(9.0, 3.0));  // 3^2
	}

	@Test
	void insideRadiusIsInRange() {
		assertTrue(ExplosionLogic.inRange(0.0, 4.0));
		assertTrue(ExplosionLogic.inRange(15.9, 4.0));
	}

	@Test
	void outsideRadiusIsNotInRange() {
		assertFalse(ExplosionLogic.inRange(16.1, 4.0));
		assertFalse(ExplosionLogic.inRange(100.0, 4.0));
	}
}
