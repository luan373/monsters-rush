package com.monstersrush.game;

/**
 * Server-authoritative phases of a match.
 */
public enum GamePhase {
	/** No match running (or match just finished). */
	IDLE,
	/** Initial build/preparation period before wave 1. */
	PREPARING,
	/** A wave is spawning/active; monsters are attacking. */
	WAVE_ACTIVE,
	/** Between waves; players reinforce their defense. */
	INTERMISSION,
	/** The Crystal was destroyed; the match is over. */
	ENDED
}
