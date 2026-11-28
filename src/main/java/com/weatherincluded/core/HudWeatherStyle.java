package com.weatherincluded.core;

/**
 * Visual presentation style for the weather & forecast module inside the HUD widget.
 */
public enum HudWeatherStyle {
	CHIPS("chips"),
	OVERLAP_BADGE("overlap_badge"),
	ICON_LABEL("icon_label"),
	ICON_ONLY("icon_only"),
	HIDDEN("hidden");

	private final String id;

	HudWeatherStyle(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public String translationKey() {
		return "weather_included.weather_style." + this.id;
	}

	public HudWeatherStyle next() {
		HudWeatherStyle[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
