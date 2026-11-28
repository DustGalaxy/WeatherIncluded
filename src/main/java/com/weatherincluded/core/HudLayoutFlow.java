package com.weatherincluded.core;

/**
 * Spatial arrangement of active modules inside the live HUD container.
 */
public enum HudLayoutFlow {
	STACK("stack"),
	ROW("row"),
	SPLIT_LEFT("split_left");

	private final String id;

	HudLayoutFlow(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public String translationKey() {
		return "weather_included.flow." + this.id;
	}

	public HudLayoutFlow next() {
		HudLayoutFlow[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
