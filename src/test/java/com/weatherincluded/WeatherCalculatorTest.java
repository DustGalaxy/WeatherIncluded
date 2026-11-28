package com.weatherincluded;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.weatherincluded.core.DimensionKind;
import com.weatherincluded.core.MoonPhase;
import com.weatherincluded.core.PhantomStatus;
import com.weatherincluded.core.PrecipitationKind;
import com.weatherincluded.core.WeatherCalculator;
import com.weatherincluded.core.WeatherCalculator.ForecastStep;
import com.weatherincluded.core.WeatherCalculator.NextTransition;
import com.weatherincluded.core.WeatherCondition;
import com.weatherincluded.core.WeatherForecast;
import com.weatherincluded.core.WeatherForecast.EventType;
import com.weatherincluded.core.WeatherForecast.ForecastEvent;
import com.weatherincluded.core.WeatherSnapshot;
import java.util.List;
import org.junit.jupiter.api.Test;

class WeatherCalculatorTest {
	@Test
	void resolvesLocalWeatherByDimensionBiomeAndTime() {
		assertEquals(
			WeatherCondition.CLEAR_DAY,
			WeatherCalculator.resolveCondition(DimensionKind.OVERWORLD, PrecipitationKind.RAIN, false, false, false)
		);
		assertEquals(
			WeatherCondition.CLEAR_NIGHT,
			WeatherCalculator.resolveCondition(DimensionKind.OVERWORLD, PrecipitationKind.RAIN, false, false, true)
		);
		assertEquals(
			WeatherCondition.SNOW,
			WeatherCalculator.resolveCondition(DimensionKind.OVERWORLD, PrecipitationKind.SNOW, true, false, false)
		);
		assertEquals(
			WeatherCondition.THUNDER_RAIN,
			WeatherCalculator.resolveCondition(DimensionKind.OVERWORLD, PrecipitationKind.RAIN, true, true, false)
		);
		assertEquals(
			WeatherCondition.THUNDER_SNOW,
			WeatherCalculator.resolveCondition(DimensionKind.OVERWORLD, PrecipitationKind.SNOW, true, true, false)
		);
		assertEquals(
			WeatherCondition.DRY_RAIN,
			WeatherCalculator.resolveCondition(DimensionKind.OVERWORLD, PrecipitationKind.NONE, true, false, false)
		);
		assertEquals(
			WeatherCondition.DRY_THUNDER,
			WeatherCalculator.resolveCondition(DimensionKind.OVERWORLD, PrecipitationKind.NONE, true, true, false)
		);
		assertEquals(
			WeatherCondition.NETHER,
			WeatherCalculator.resolveCondition(DimensionKind.NETHER, PrecipitationKind.NONE, true, true, true)
		);
		assertEquals(
			WeatherCondition.END,
			WeatherCalculator.resolveCondition(DimensionKind.END, PrecipitationKind.NONE, false, false, false)
		);
	}

	@Test
	void formatsDayClockAndSleepReadinessAccurately() {
		assertEquals(1, WeatherCalculator.dayNumber(0));
		assertEquals(1, WeatherCalculator.dayNumber(23999));
		assertEquals(15, WeatherCalculator.dayNumber(24000L * 14));

		assertEquals("06:00", WeatherCalculator.formatClock(0, true));
		assertEquals("6:00 AM", WeatherCalculator.formatClock(0, false));
		assertEquals("12:00", WeatherCalculator.formatClock(6000, true));
		assertEquals("12:00 PM", WeatherCalculator.formatClock(6000, false));
		assertEquals("18:00", WeatherCalculator.formatClock(12000, true));
		assertEquals("00:00", WeatherCalculator.formatClock(18000, true));
		assertEquals("12:00 AM", WeatherCalculator.formatClock(18000, false));

		assertFalse(WeatherCalculator.canSleep(DimensionKind.OVERWORLD, 6000, false, false));
		assertTrue(WeatherCalculator.canSleep(DimensionKind.OVERWORLD, 6000, true, true));
		assertTrue(WeatherCalculator.canSleep(DimensionKind.OVERWORLD, 13000, false, false));
		assertFalse(WeatherCalculator.canSleep(DimensionKind.NETHER, 15000, true, true));
	}

	@Test
	void evaluatesMoonPhasesPhantomCountdownsAndForecastTimeline() {
		assertEquals(MoonPhase.FULL_MOON, MoonPhase.fromIndex(0));
		assertEquals(100, MoonPhase.FULL_MOON.slimePercent());
		assertEquals(MoonPhase.NEW_MOON, MoonPhase.fromIndex(4));
		assertEquals(0, MoonPhase.NEW_MOON.slimePercent());
		assertEquals(MoonPhase.WAXING_GIBBOUS, MoonPhase.fromIndex(-1));

		assertEquals(PhantomStatus.UNKNOWN, WeatherCalculator.phantomStatus(-1));
		assertEquals(PhantomStatus.SAFE, WeatherCalculator.phantomStatus(24000));
		assertEquals(PhantomStatus.WARNING, WeatherCalculator.phantomStatus(48000));
		assertEquals(PhantomStatus.DANGER, WeatherCalculator.phantomStatus(72000));
		assertEquals(24000, WeatherCalculator.ticksUntilPhantoms(48000));
		assertEquals(0, WeatherCalculator.ticksUntilPhantoms(90000));
		assertEquals("20m", WeatherCalculator.formatDurationShort(24000));
		assertEquals("4m 20s", WeatherCalculator.formatDurationShort(5200));
		assertEquals("15s", WeatherCalculator.formatDurationShort(300));
		assertEquals("4m", WeatherCalculator.formatMinutesCompact(5200));

		List<ForecastStep> steps = WeatherCalculator.buildForecastSteps(WeatherSnapshot.SAMPLE_CLEAR);
		assertEquals(6, steps.size());
		assertEquals(WeatherCondition.CLEAR_DAY, steps.get(0).condition());
		assertEquals(WeatherCondition.RAIN, steps.get(2).condition());
		assertEquals(WeatherCondition.THUNDER_RAIN, steps.get(4).condition());

		NextTransition next = WeatherCalculator.nextTransition(WeatherSnapshot.SAMPLE_CLEAR);
		assertNotNull(next);
		assertEquals(WeatherCondition.RAIN, next.nextCondition());
		assertEquals(5200, next.ticksRemaining());
	}

	@Test
	void summarizesForecastEventsAndTicksDown() {
		assertNull(WeatherCalculator.computeNextForecastEvent(WeatherForecast.UNAVAILABLE));

		WeatherForecast rainSoon = new WeatherForecast(true, false, false, 0, 5200, 9000);
		ForecastEvent event1 = WeatherCalculator.computeNextForecastEvent(rainSoon);
		assertNotNull(event1);
		assertEquals(EventType.RAIN_STARTS, event1.type());
		assertEquals(5200, event1.ticksRemaining());
		assertEquals(5199, rainSoon.tickDown().rainTicks());

		WeatherForecast storming = new WeatherForecast(true, true, true, 0, 4000, 1200);
		ForecastEvent event2 = WeatherCalculator.computeNextForecastEvent(storming);
		assertNotNull(event2);
		assertEquals(EventType.THUNDER_ENDS, event2.type());
		assertEquals(1200, event2.ticksRemaining());
	}
}
