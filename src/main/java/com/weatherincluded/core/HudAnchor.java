package com.weatherincluded.core;

/**
 * Screen anchor presets and free-form custom positioning for the HUD widget.
 */
public enum HudAnchor {
	TOP_LEFT("top_left"),
	TOP_CENTER("top_center"),
	TOP_RIGHT("top_right"),
	BOTTOM_LEFT("bottom_left"),
	BOTTOM_RIGHT("bottom_right"),
	ABOVE_HOTBAR("above_hotbar"),
	CUSTOM("custom");

	private final String id;

	HudAnchor(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public String translationKey() {
		return "weather_included.anchor." + this.id;
	}

	public HudAnchor next() {
		HudAnchor[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
