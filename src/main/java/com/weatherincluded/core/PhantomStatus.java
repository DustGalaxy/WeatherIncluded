package com.weatherincluded.core;

/**
 * Phantom spawning threshold status based on {@code TIME_SINCE_REST} ticks.
 */
public enum PhantomStatus {
	UNKNOWN,
	SAFE,
	WARNING,
	DANGER
}
