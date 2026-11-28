package com.weatherincluded.core;

/**
 * Server-synced Overworld weather countdown timers (unavailable on vanilla-only servers).
 */
public record WeatherForecast(
	boolean available,
	boolean raining,
	boolean thundering,
	int clearWeatherTicks,
	int rainTicks,
	int thunderTicks
) {
	public static final WeatherForecast UNAVAILABLE = new WeatherForecast(false, false, false, 0, 0, 0);

	public enum EventType {
		RAIN_STARTS("weather_included.hud.forecast.rain_starts"),
		RAIN_ENDS("weather_included.hud.forecast.rain_ends"),
		THUNDER_STARTS("weather_included.hud.forecast.thunder_starts"),
		THUNDER_ENDS("weather_included.hud.forecast.thunder_ends"),
		CLEAR_FOR("weather_included.hud.forecast.clear_for");

		private final String translationKey;

		EventType(String translationKey) {
			this.translationKey = translationKey;
		}

		public String translationKey() {
			return this.translationKey;
		}
	}

	public record ForecastEvent(EventType type, int ticksRemaining) {
	}

	public WeatherForecast tickDown() {
		if (!this.available) {
			return this;
		}
		return new WeatherForecast(
			true,
			this.raining,
			this.thundering,
			Math.max(0, this.clearWeatherTicks - 1),
			Math.max(0, this.rainTicks - 1),
			Math.max(0, this.thunderTicks - 1)
		);
	}
}
