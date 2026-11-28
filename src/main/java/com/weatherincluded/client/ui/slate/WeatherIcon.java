package com.weatherincluded.client.ui.slate;

import com.weatherincluded.client.compat.McCompat;
import com.weatherincluded.client.compat.McCompat.GuiDraw;
import com.weatherincluded.core.MoonPhase;
import com.weatherincluded.core.PhantomStatus;
import com.weatherincluded.core.WeatherCondition;

/**
 * Full-color 16x16 pixel-art weather, lunar phase, and survival icons packed in
 * {@code textures/gui/weather_icons.png} (128x128 atlas, 16x16 cells).
 */
public enum WeatherIcon {
	SUN(0, 0),
	RAIN(1, 0),
	SNOW(2, 0),
	THUNDER_RAIN(3, 0),
	THUNDER_SNOW(4, 0),
	DRY_RAIN(5, 0),
	DRY_THUNDER(6, 0),
	CLOCK(7, 0),

	FULL_MOON(0, 1),
	WANING_GIBBOUS(1, 1),
	THIRD_QUARTER(2, 1),
	WANING_CRESCENT(3, 1),
	NEW_MOON(4, 1),
	WAXING_CRESCENT(5, 1),
	FIRST_QUARTER(6, 1),
	WAXING_GIBBOUS(7, 1),

	NETHER(0, 2),
	END(1, 2),
	BED_SLEEP(2, 2),
	PHANTOM_SAFE(3, 2),
	PHANTOM_WARN(4, 2),
	PHANTOM_DANGER(5, 2),
	FORECAST(6, 2),
	BIOME(7, 2),

	CALENDAR(0, 3);

	public static final int ATLAS_SIZE = 128;
	public static final int ICON_SIZE = 16;

	private final int col;
	private final int row;

	WeatherIcon(int col, int row) {
		this.col = col;
		this.row = row;
	}

	public void draw(GuiDraw graphics, int x, int y) {
		draw(graphics, x, y, ICON_SIZE, 0xFFFFFFFF);
	}

	public void draw(GuiDraw graphics, int x, int y, int size) {
		draw(graphics, x, y, size, 0xFFFFFFFF);
	}

	public void draw(GuiDraw graphics, int x, int y, int size, int argb) {
		graphics.blitTintedScaled(
			McCompat.id("weather_included", "textures/gui/weather_icons.png"),
			x,
			y,
			size,
			size,
			this.col * (float) ICON_SIZE,
			this.row * (float) ICON_SIZE,
			ICON_SIZE,
			ICON_SIZE,
			ATLAS_SIZE,
			ATLAS_SIZE,
			argb
		);
	}

	public static WeatherIcon forMoonPhase(MoonPhase phase) {
		return switch (phase) {
			case FULL_MOON -> FULL_MOON;
			case WANING_GIBBOUS -> WANING_GIBBOUS;
			case THIRD_QUARTER -> THIRD_QUARTER;
			case WANING_CRESCENT -> WANING_CRESCENT;
			case NEW_MOON -> NEW_MOON;
			case WAXING_CRESCENT -> WAXING_CRESCENT;
			case FIRST_QUARTER -> FIRST_QUARTER;
			case WAXING_GIBBOUS -> WAXING_GIBBOUS;
		};
	}

	public static WeatherIcon forCondition(WeatherCondition condition, MoonPhase moonPhase) {
		return switch (condition) {
			case CLEAR_DAY -> SUN;
			case CLEAR_NIGHT -> forMoonPhase(moonPhase);
			case RAIN -> RAIN;
			case SNOW -> SNOW;
			case THUNDER_RAIN -> THUNDER_RAIN;
			case THUNDER_SNOW -> THUNDER_SNOW;
			case DRY_RAIN -> DRY_RAIN;
			case DRY_THUNDER -> DRY_THUNDER;
			case NETHER -> NETHER;
			case END -> END;
		};
	}

	public static WeatherIcon forPhantomStatus(PhantomStatus status) {
		return switch (status) {
			case DANGER -> PHANTOM_DANGER;
			case WARNING -> PHANTOM_WARN;
			case SAFE, UNKNOWN -> PHANTOM_SAFE;
		};
	}
}
