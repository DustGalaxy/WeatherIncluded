package com.weatherincluded.core;

/**
 * Display style for lunar phase indicator inside the HUD widget.
 */
public enum HudMoonStyle {
	ICON("icon"),
	ICON_AND_NAME("icon_and_name"),
	HIDDEN("hidden");

	private final String id;

	HudMoonStyle(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public String translationKey() {
		return "weather_included.moon_style." + this.id;
	}

	public HudMoonStyle next() {
		HudMoonStyle[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
