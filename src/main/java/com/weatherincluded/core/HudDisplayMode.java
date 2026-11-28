package com.weatherincluded.core;

/**
 * Preset and custom visual layouts for the Weather Included HUD widget.
 */
public enum HudDisplayMode {
	FORECAST_CHIPS("forecast_chips"),
	COMPACT_BADGE("compact_badge"),
	HYBRID_PILL("hybrid_pill"),
	ICON_OVERLAP("icon_overlap"),
	DETAILED_CARD("detailed_card"),
	CUSTOM("custom");

	private final String id;

	HudDisplayMode(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public String translationKey() {
		return "weather_included.mode." + this.id;
	}

	public HudDisplayMode nextPreset() {
		return switch (this) {
			case FORECAST_CHIPS -> COMPACT_BADGE;
			case COMPACT_BADGE -> HYBRID_PILL;
			case HYBRID_PILL -> ICON_OVERLAP;
			case ICON_OVERLAP -> DETAILED_CARD;
			case DETAILED_CARD, CUSTOM -> FORECAST_CHIPS;
		};
	}

	public HudDisplayMode next() {
		return nextPreset();
	}
}
