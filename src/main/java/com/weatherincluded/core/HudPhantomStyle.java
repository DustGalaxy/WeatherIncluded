package com.weatherincluded.core;

/**
 * Display style for phantom insomnia status (pure glowing eyes vs full icon + countdown text).
 */
public enum HudPhantomStyle {
	EYES_ICON("eyes_icon"),
	ICON_AND_TIMER("icon_and_timer"),
	HIDDEN("hidden");

	private final String id;

	HudPhantomStyle(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public String translationKey() {
		return "weather_included.phantom_style." + this.id;
	}

	public HudPhantomStyle next() {
		HudPhantomStyle[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
