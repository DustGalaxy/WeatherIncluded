package com.weatherincluded.core;

import com.weatherincluded.core.WeatherForecast.EventType;
import com.weatherincluded.core.WeatherForecast.ForecastEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pure Java calculations for local weather resolution, day counter, clock formatting,
 * sleep readiness, phantom countdowns, and forecast timelines.
 */
public final class WeatherCalculator {
	public static final int TICKS_PER_DAY = 24000;
	public static final int TICKS_PER_MINUTE = 1200;
	public static final int PHANTOM_WARNING_TICKS = 48000;
	public static final int PHANTOM_DANGER_TICKS = 72000;

	public record ForecastStep(int offsetMinutes, WeatherCondition condition, int intensityPercent) {
	}

	public record NextTransition(WeatherCondition nextCondition, int ticksRemaining) {
	}

	private WeatherCalculator() {
	}

	public static int dayNumber(long totalWorldDayTicks) {
		if (totalWorldDayTicks <= 0L) {
			return 1;
		}
		return (int) (totalWorldDayTicks / TICKS_PER_DAY) + 1;
	}

	public static PrecipitationKind inferLocalPrecipitation(WeatherCondition condition) {
		if (condition == null) {
			return PrecipitationKind.RAIN;
		}
		return switch (condition) {
			case SNOW, THUNDER_SNOW -> PrecipitationKind.SNOW;
			case DRY_RAIN, DRY_THUNDER, NETHER, END -> PrecipitationKind.NONE;
			default -> PrecipitationKind.RAIN;
		};
	}

	public static WeatherCondition resolveCondition(
		DimensionKind dimension,
		PrecipitationKind localPrecip,
		boolean worldRaining,
		boolean worldThundering,
		boolean isNight
	) {
		if (dimension == DimensionKind.NETHER) {
			return WeatherCondition.NETHER;
		}
		if (dimension == DimensionKind.END) {
			return WeatherCondition.END;
		}
		if (worldThundering) {
			return switch (localPrecip) {
				case SNOW -> WeatherCondition.THUNDER_SNOW;
				case RAIN -> WeatherCondition.THUNDER_RAIN;
				case NONE -> WeatherCondition.DRY_THUNDER;
			};
		}
		if (worldRaining) {
			return switch (localPrecip) {
				case SNOW -> WeatherCondition.SNOW;
				case RAIN -> WeatherCondition.RAIN;
				case NONE -> WeatherCondition.DRY_RAIN;
			};
		}
		return isNight ? WeatherCondition.CLEAR_NIGHT : WeatherCondition.CLEAR_DAY;
	}

	public static boolean isNight(long dayTimeTicks) {
		int timeOfDay = Math.floorMod((int) (dayTimeTicks % TICKS_PER_DAY), TICKS_PER_DAY);
		return timeOfDay >= 12542 && timeOfDay <= 23459;
	}

	public static boolean canSleep(DimensionKind dimension, long dayTimeTicks, boolean worldRaining, boolean worldThundering) {
		if (dimension != DimensionKind.OVERWORLD) {
			return false;
		}
		if (worldThundering) {
			return true;
		}
		int timeOfDay = Math.floorMod((int) (dayTimeTicks % TICKS_PER_DAY), TICKS_PER_DAY);
		if (worldRaining) {
			return timeOfDay >= 12010 && timeOfDay <= 23991;
		}
		return timeOfDay >= 12542 && timeOfDay <= 23459;
	}

	public static String formatClock(long dayTimeTicks, boolean use24Hour) {
		int timeOfDay = Math.floorMod((int) (dayTimeTicks % TICKS_PER_DAY), TICKS_PER_DAY);
		int totalMinutes = ((timeOfDay + 6000) % TICKS_PER_DAY) * 1440 / TICKS_PER_DAY;
		int hour24 = totalMinutes / 60;
		int minute = totalMinutes % 60;
		if (use24Hour) {
			return String.format(Locale.ROOT, "%02d:%02d", hour24, minute);
		}
		String suffix = hour24 >= 12 ? "PM" : "AM";
		int hour12 = hour24 % 12;
		if (hour12 == 0) {
			hour12 = 12;
		}
		return String.format(Locale.ROOT, "%d:%02d %s", hour12, minute, suffix);
	}

	public static PhantomStatus phantomStatus(int timeSinceRestTicks) {
		if (timeSinceRestTicks < 0) {
			return PhantomStatus.UNKNOWN;
		}
		if (timeSinceRestTicks >= PHANTOM_DANGER_TICKS) {
			return PhantomStatus.DANGER;
		}
		if (timeSinceRestTicks >= PHANTOM_WARNING_TICKS) {
			return PhantomStatus.WARNING;
		}
		return PhantomStatus.SAFE;
	}

	public static int ticksUntilPhantoms(int timeSinceRestTicks) {
		if (timeSinceRestTicks < 0) {
			return -1;
		}
		return Math.max(0, PHANTOM_DANGER_TICKS - timeSinceRestTicks);
	}

	public static String formatDurationShort(int ticks) {
		int totalSeconds = Math.max(0, ticks / 20);
		int hours = totalSeconds / 3600;
		int minutes = (totalSeconds % 3600) / 60;
		int seconds = totalSeconds % 60;
		if (hours > 0) {
			return minutes > 0 ? (hours + "h " + minutes + "m") : (hours + "h");
		}
		if (minutes > 0) {
			return seconds > 0 && minutes < 10 ? (minutes + "m " + seconds + "s") : (minutes + "m");
		}
		return seconds + "s";
	}

	public static String formatMinutesCompact(int ticks) {
		int clamped = Math.max(0, ticks);
		int totalMinutes = Math.max(1, Math.round(clamped / (float) TICKS_PER_MINUTE));
		if (clamped < 900) {
			return "<1m";
		}
		if (totalMinutes >= 60) {
			int hours = totalMinutes / 60;
			return hours + "h";
		}
		return totalMinutes + "m";
	}

	public static ForecastEvent computeNextForecastEvent(WeatherForecast forecast) {
		if (forecast == null || !forecast.available()) {
			return null;
		}
		if (forecast.clearWeatherTicks() > 0) {
			return new ForecastEvent(EventType.CLEAR_FOR, forecast.clearWeatherTicks());
		}
		if (forecast.thundering()) {
			return new ForecastEvent(EventType.THUNDER_ENDS, Math.max(0, forecast.thunderTicks()));
		}
		if (forecast.raining()) {
			if (forecast.thunderTicks() > 0 && forecast.thunderTicks() < forecast.rainTicks()) {
				return new ForecastEvent(EventType.THUNDER_STARTS, forecast.thunderTicks());
			}
			return new ForecastEvent(EventType.RAIN_ENDS, Math.max(0, forecast.rainTicks()));
		}
		if (forecast.thunderTicks() > 0 && (forecast.rainTicks() <= 0 || forecast.thunderTicks() < forecast.rainTicks())) {
			return new ForecastEvent(EventType.THUNDER_STARTS, forecast.thunderTicks());
		}
		return new ForecastEvent(EventType.RAIN_STARTS, Math.max(0, forecast.rainTicks()));
	}

	public static NextTransition nextTransition(WeatherSnapshot snapshot) {
		if (snapshot == null || snapshot.dimension() != DimensionKind.OVERWORLD) {
			return null;
		}
		WeatherForecast forecast = snapshot.forecast();
		if (forecast == null || !forecast.available()) {
			return null;
		}
		ForecastEvent event = computeNextForecastEvent(forecast);
		if (event == null) {
			return null;
		}
		PrecipitationKind precip = inferLocalPrecipitation(snapshot.condition());
		boolean futureNight = isNight(snapshot.dayTimeTicks() + (long) event.ticksRemaining());
		boolean futureRain;
		boolean futureThunder;
		switch (event.type()) {
			case RAIN_STARTS, CLEAR_FOR -> {
				futureRain = true;
				futureThunder = false;
			}
			case THUNDER_STARTS -> {
				futureRain = true;
				futureThunder = true;
			}
			case THUNDER_ENDS -> {
				futureThunder = false;
				futureRain = forecast.rainTicks() > event.ticksRemaining();
			}
			case RAIN_ENDS -> {
				futureRain = false;
				futureThunder = false;
			}
			default -> {
				futureRain = false;
				futureThunder = false;
			}
		}
		WeatherCondition nextCond = resolveCondition(snapshot.dimension(), precip, futureRain, futureThunder, futureNight);
		return new NextTransition(nextCond, event.ticksRemaining());
	}

	public static List<ForecastStep> buildForecastSteps(WeatherSnapshot snapshot) {
		List<ForecastStep> steps = new ArrayList<>(6);
		if (snapshot == null) {
			return steps;
		}
		PrecipitationKind precip = inferLocalPrecipitation(snapshot.condition());
		WeatherForecast forecast = snapshot.forecast();
		boolean hasForecast = forecast != null && forecast.available() && snapshot.dimension() == DimensionKind.OVERWORLD;

		for (int i = 0; i < 6; i++) {
			int offsetMinutes = i * 3;
			int offsetTicks = offsetMinutes * TICKS_PER_MINUTE;
			WeatherCondition cond;
			if (i == 0 || !hasForecast) {
				cond = i == 0
					? snapshot.condition()
					: resolveCondition(
						snapshot.dimension(),
						precip,
						snapshot.condition() == WeatherCondition.RAIN
							|| snapshot.condition() == WeatherCondition.SNOW
							|| snapshot.condition() == WeatherCondition.DRY_RAIN
							|| snapshot.condition() == WeatherCondition.THUNDER_RAIN
							|| snapshot.condition() == WeatherCondition.THUNDER_SNOW
							|| snapshot.condition() == WeatherCondition.DRY_THUNDER,
						snapshot.condition() == WeatherCondition.THUNDER_RAIN
							|| snapshot.condition() == WeatherCondition.THUNDER_SNOW
							|| snapshot.condition() == WeatherCondition.DRY_THUNDER,
						isNight(snapshot.dayTimeTicks() + (long) offsetTicks)
					);
			} else {
				boolean r = forecast.raining();
				boolean th = forecast.thundering();
				if (forecast.clearWeatherTicks() > 0) {
					if (offsetTicks >= forecast.clearWeatherTicks()) {
						r = true;
					} else {
						r = false;
						th = false;
					}
				} else {
					if (forecast.rainTicks() > 0 && offsetTicks >= forecast.rainTicks()) {
						r = !r;
						if (!r) {
							th = false;
						}
					}
					if (r && forecast.thunderTicks() > 0 && offsetTicks >= forecast.thunderTicks()) {
						th = !forecast.thundering();
					}
				}
				cond = resolveCondition(snapshot.dimension(), precip, r, th, isNight(snapshot.dayTimeTicks() + (long) offsetTicks));
			}
			int intensity = switch (cond) {
				case THUNDER_RAIN, THUNDER_SNOW, DRY_THUNDER -> 96;
				case RAIN, SNOW, DRY_RAIN -> 72;
				default -> 6;
			};
			steps.add(new ForecastStep(offsetMinutes, cond, intensity));
		}
		return steps;
	}
}
