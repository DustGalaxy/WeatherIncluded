package com.weatherincluded.core;

/**
 * Immutable snapshot of weather, lunar, clock, day counter, biome, phantom, and forecast telemetry.
 */
public record WeatherSnapshot(
	WeatherCondition condition,
	MoonPhase moonPhase,
	int dayTimeTicks,
	int dayNumber,
	boolean canSleepNow,
	String biomeName,
	BiomeIconId biomeIcon,
	DimensionKind dimension,
	int timeSinceRestTicks,
	WeatherForecast forecast
) {
	public WeatherSnapshot {
		if (biomeIcon == null) {
			biomeIcon = BiomeIconId.PLAINS;
		}
	}

	public static final WeatherSnapshot SAMPLE_CLEAR = new WeatherSnapshot(
		WeatherCondition.CLEAR_DAY,
		MoonPhase.FULL_MOON,
		4200,
		14,
		false,
		"Plains",
		BiomeIconId.PLAINS,
		DimensionKind.OVERWORLD,
		18000,
		new WeatherForecast(true, false, false, 0, 5200, 9400)
	);
}
