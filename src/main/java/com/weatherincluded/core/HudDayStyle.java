package com.weatherincluded.core;

/**
 * Display style for the Minecraft world day counter inside HUD and dashboards.
 */
public enum HudDayStyle {
	CALENDAR_ICON("calendar_icon"),
	WORD("word"),
	HASH("hash"),
	HIDDEN("hidden");

	private final String id;

	HudDayStyle(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public String translationKey() {
		return "weather_included.day_style." + this.id;
	}

	public HudDayStyle next() {
		HudDayStyle[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
