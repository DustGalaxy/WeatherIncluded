package com.weatherincluded.core;

/**
 * Vanilla 8-day lunar cycle mapped to slime chunk spawn factor.
 */
public enum MoonPhase {
	FULL_MOON(0, "full_moon", 1.0),
	WANING_GIBBOUS(1, "waning_gibbous", 0.75),
	THIRD_QUARTER(2, "third_quarter", 0.50),
	WANING_CRESCENT(3, "waning_crescent", 0.25),
	NEW_MOON(4, "new_moon", 0.0),
	WAXING_CRESCENT(5, "waxing_crescent", 0.25),
	FIRST_QUARTER(6, "first_quarter", 0.50),
	WAXING_GIBBOUS(7, "waxing_gibbous", 0.75);

	private final int index;
	private final String id;
	private final double slimeMultiplier;

	MoonPhase(int index, String id, double slimeMultiplier) {
		this.index = index;
		this.id = id;
		this.slimeMultiplier = slimeMultiplier;
	}

	public int index() {
		return this.index;
	}

	public String id() {
		return this.id;
	}

	public double slimeMultiplier() {
		return this.slimeMultiplier;
	}

	public int slimePercent() {
		return (int) Math.round(this.slimeMultiplier * 100.0);
	}

	public String translationKey() {
		return "weather_included.moon." + this.id;
	}

	public static MoonPhase fromIndex(int index) {
		MoonPhase[] values = values();
		return values[Math.floorMod(index, values.length)];
	}
}
