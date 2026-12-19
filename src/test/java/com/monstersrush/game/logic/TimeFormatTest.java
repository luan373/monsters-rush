package com.monstersrush.game.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeFormatTest {

	@Test
	void formatsZeroAndSingleDigits() {
		assertEquals("00:00", TimeFormat.format(0));
		assertEquals("00:09", TimeFormat.format(9));
	}

	@Test
	void formatsMinutesAndSeconds() {
		assertEquals("01:05", TimeFormat.format(65));
		assertEquals("59:59", TimeFormat.format(3599));
		assertEquals("60:00", TimeFormat.format(3600));
	}
}
