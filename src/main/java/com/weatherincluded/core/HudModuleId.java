package com.weatherincluded.core;

/**
 * Reorderable modular building blocks that compose the live Weather Included HUD widget.
 */
public enum HudModuleId {
	WEATHER("weather"),
	DAY("day"),
	STATUS_ICONS("status_icons"),
	CLOCK("clock"),
	BIOME("biome");

	private final String id;

	HudModuleId(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public String translationKey() {
		return "weather_included.module." + this.id;
	}
}
