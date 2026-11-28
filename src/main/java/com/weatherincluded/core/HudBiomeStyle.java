package com.weatherincluded.core;

/**
 * Presentation styles for the HUD biome module.
 */
public enum HudBiomeStyle {
	ICON_AND_NAME("weather_included.biome_style.icon_and_name"),
	ICON_ONLY("weather_included.biome_style.icon_only"),
	NAME_ONLY("weather_included.biome_style.name_only"),
	HIDDEN("weather_included.biome_style.hidden");

	private final String translationKey;

	HudBiomeStyle(String translationKey) {
		this.translationKey = translationKey;
	}

	public String translationKey() {
		return this.translationKey;
	}

	public HudBiomeStyle next() {
		HudBiomeStyle[] vals = values();
		return vals[(ordinal() + 1) % vals.length];
	}
}
