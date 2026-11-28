package com.weatherincluded.core;

/**
 * Display style for sleep readiness badge inside the HUD widget.
 */
public enum HudSleepStyle {
	DIMMED_OR_LIT("dimmed_or_lit"),
	ONLY_WHEN_READY("only_when_ready"),
	HIDDEN("hidden");

	private final String id;

	HudSleepStyle(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public String translationKey() {
		return "weather_included.sleep_style." + this.id;
	}

	public HudSleepStyle next() {
		HudSleepStyle[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
