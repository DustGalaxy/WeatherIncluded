package com.weatherincluded.core;

/**
 * Resolved local weather condition shown in the HUD.
 */
public enum WeatherCondition {
	CLEAR_DAY("clear_day"),
	CLEAR_NIGHT("clear_night"),
	RAIN("rain"),
	SNOW("snow"),
	THUNDER_RAIN("thunder_rain"),
	THUNDER_SNOW("thunder_snow"),
	DRY_RAIN("dry_rain"),
	DRY_THUNDER("dry_thunder"),
	NETHER("nether"),
	END("end");

	private final String id;

	WeatherCondition(String id) {
		this.id = id;
	}

	public String id() {
		return this.id;
	}

	public String translationKey() {
		return "weather_included.condition." + this.id;
	}
}
