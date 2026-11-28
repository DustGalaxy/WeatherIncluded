package com.weatherincluded.config;

import com.weatherincluded.core.HudAnchor;
import com.weatherincluded.core.HudBiomeStyle;
import com.weatherincluded.core.HudDayStyle;
import com.weatherincluded.core.HudDisplayMode;
import com.weatherincluded.core.HudLayoutFlow;
import com.weatherincluded.core.HudModuleId;
import com.weatherincluded.core.HudMoonStyle;
import com.weatherincluded.core.HudPhantomStyle;
import com.weatherincluded.core.HudSleepStyle;
import com.weatherincluded.core.HudWeatherStyle;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Persistent user configuration stored in {@code config/weather_included.json}.
 */
public final class ModConfig {
	public boolean hudEnabled = true;
	public HudDisplayMode displayMode = HudDisplayMode.FORECAST_CHIPS;
	public UiTheme uiTheme = UiTheme.DARK_SLATE;
	public boolean frameless = false;
	public float backgroundOpacity = 0.88f;
	public float hudScale = 1.0f;
	public HudAnchor anchor = HudAnchor.TOP_LEFT;
	public int offsetX = 0;
	public int offsetY = 0;

	public HudLayoutFlow layoutFlow = HudLayoutFlow.STACK;
	public HudWeatherStyle weatherStyle = HudWeatherStyle.CHIPS;
	public HudDayStyle dayStyle = HudDayStyle.CALENDAR_ICON;
	public HudSleepStyle sleepStyle = HudSleepStyle.DIMMED_OR_LIT;
	public HudPhantomStyle phantomStyle = HudPhantomStyle.EYES_ICON;
	public HudMoonStyle moonStyle = HudMoonStyle.ICON;
	public HudBiomeStyle biomeStyle = HudBiomeStyle.HIDDEN;
	public List<HudModuleId> moduleOrder = defaultModuleOrder(HudDisplayMode.FORECAST_CHIPS);

	public boolean showWeatherLabel = true;
	public boolean showTime = false;
	public boolean use24HourClock = true;
	public boolean showMoonPhase = true;
	public boolean showSleepIndicator = true;
	public boolean showBiome = false;
	public boolean showPhantomTimer = true;
	public boolean showForecast = true;
	public boolean hideInDebugScreen = true;
	public boolean hideInOtherDimensions = false;

	public static List<HudModuleId> defaultModuleOrder(HudDisplayMode mode) {
		if (mode == HudDisplayMode.DETAILED_CARD) {
			return new ArrayList<>(List.of(
				HudModuleId.WEATHER,
				HudModuleId.DAY,
				HudModuleId.BIOME,
				HudModuleId.STATUS_ICONS,
				HudModuleId.CLOCK
			));
		}
		if (mode == HudDisplayMode.COMPACT_BADGE || mode == HudDisplayMode.HYBRID_PILL || mode == HudDisplayMode.ICON_OVERLAP) {
			return new ArrayList<>(List.of(
				HudModuleId.WEATHER,
				HudModuleId.DAY,
				HudModuleId.STATUS_ICONS,
				HudModuleId.CLOCK,
				HudModuleId.BIOME
			));
		}
		return new ArrayList<>(List.of(
			HudModuleId.DAY,
			HudModuleId.STATUS_ICONS,
			HudModuleId.WEATHER,
			HudModuleId.CLOCK,
			HudModuleId.BIOME
		));
	}

	public void applyPreset(HudDisplayMode preset) {
		if (preset == null || preset == HudDisplayMode.CUSTOM) {
			return;
		}
		this.displayMode = preset;
		this.moduleOrder = defaultModuleOrder(preset);
		switch (preset) {
			case FORECAST_CHIPS -> {
				this.layoutFlow = HudLayoutFlow.STACK;
				this.weatherStyle = HudWeatherStyle.CHIPS;
				this.dayStyle = HudDayStyle.CALENDAR_ICON;
				this.sleepStyle = HudSleepStyle.DIMMED_OR_LIT;
				this.phantomStyle = HudPhantomStyle.EYES_ICON;
				this.moonStyle = HudMoonStyle.ICON;
				this.biomeStyle = HudBiomeStyle.HIDDEN;
				this.showTime = false;
				this.showForecast = true;
			}
			case COMPACT_BADGE -> {
				this.layoutFlow = HudLayoutFlow.SPLIT_LEFT;
				this.weatherStyle = HudWeatherStyle.OVERLAP_BADGE;
				this.dayStyle = HudDayStyle.CALENDAR_ICON;
				this.sleepStyle = HudSleepStyle.DIMMED_OR_LIT;
				this.phantomStyle = HudPhantomStyle.EYES_ICON;
				this.moonStyle = HudMoonStyle.ICON;
				this.biomeStyle = HudBiomeStyle.HIDDEN;
				this.showTime = false;
				this.showForecast = true;
			}
			case HYBRID_PILL -> {
				this.layoutFlow = HudLayoutFlow.ROW;
				this.weatherStyle = HudWeatherStyle.OVERLAP_BADGE;
				this.dayStyle = HudDayStyle.CALENDAR_ICON;
				this.sleepStyle = HudSleepStyle.DIMMED_OR_LIT;
				this.phantomStyle = HudPhantomStyle.EYES_ICON;
				this.moonStyle = HudMoonStyle.ICON;
				this.biomeStyle = HudBiomeStyle.HIDDEN;
				this.showTime = false;
				this.showForecast = true;
			}
			case ICON_OVERLAP -> {
				this.layoutFlow = HudLayoutFlow.STACK;
				this.weatherStyle = HudWeatherStyle.OVERLAP_BADGE;
				this.dayStyle = HudDayStyle.HIDDEN;
				this.sleepStyle = HudSleepStyle.HIDDEN;
				this.phantomStyle = HudPhantomStyle.HIDDEN;
				this.moonStyle = HudMoonStyle.HIDDEN;
				this.biomeStyle = HudBiomeStyle.HIDDEN;
				this.showTime = false;
				this.showForecast = true;
			}
			case DETAILED_CARD -> {
				this.layoutFlow = HudLayoutFlow.STACK;
				this.weatherStyle = HudWeatherStyle.ICON_LABEL;
				this.dayStyle = HudDayStyle.WORD;
				this.sleepStyle = HudSleepStyle.ONLY_WHEN_READY;
				this.phantomStyle = HudPhantomStyle.ICON_AND_TIMER;
				this.moonStyle = HudMoonStyle.ICON_AND_NAME;
				this.biomeStyle = HudBiomeStyle.ICON_AND_NAME;
				this.showWeatherLabel = true;
				this.showTime = true;
				this.showForecast = true;
			}
			case CUSTOM -> {
			}
		}
		this.showSleepIndicator = this.sleepStyle != HudSleepStyle.HIDDEN;
		this.showPhantomTimer = this.phantomStyle != HudPhantomStyle.HIDDEN;
		this.showMoonPhase = this.moonStyle != HudMoonStyle.HIDDEN;
		this.showBiome = this.biomeStyle != HudBiomeStyle.HIDDEN;
	}

	public boolean moveModule(HudModuleId id, int delta) {
		sanitizeModuleOrder();
		int idx = this.moduleOrder.indexOf(id);
		int target = idx + delta;
		if (idx < 0 || target < 0 || target >= this.moduleOrder.size()) {
			return false;
		}
		this.moduleOrder.set(idx, this.moduleOrder.get(target));
		this.moduleOrder.set(target, id);
		this.displayMode = HudDisplayMode.CUSTOM;
		return true;
	}

	public void sanitize() {
		if (this.displayMode == null) {
			this.displayMode = HudDisplayMode.FORECAST_CHIPS;
		}
		if (this.uiTheme == null) {
			this.uiTheme = UiTheme.DARK_SLATE;
		}
		if (this.anchor == null) {
			this.anchor = HudAnchor.TOP_LEFT;
		}
		if (this.layoutFlow == null) {
			this.layoutFlow = HudLayoutFlow.STACK;
		}
		if (this.weatherStyle == null) {
			this.weatherStyle = HudWeatherStyle.CHIPS;
		}
		if (this.dayStyle == null) {
			this.dayStyle = HudDayStyle.CALENDAR_ICON;
		}
		if (this.sleepStyle == null) {
			this.sleepStyle = HudSleepStyle.DIMMED_OR_LIT;
		}
		if (this.phantomStyle == null) {
			this.phantomStyle = HudPhantomStyle.EYES_ICON;
		}
		if (this.moonStyle == null) {
			this.moonStyle = HudMoonStyle.ICON;
		}
		if (this.biomeStyle == null) {
			this.biomeStyle = this.showBiome ? HudBiomeStyle.ICON_AND_NAME : HudBiomeStyle.HIDDEN;
		}
		this.showBiome = this.biomeStyle != HudBiomeStyle.HIDDEN;
		sanitizeModuleOrder();
		if (Float.isNaN(this.backgroundOpacity) || Float.isInfinite(this.backgroundOpacity)) {
			this.backgroundOpacity = 0.88f;
		} else {
			this.backgroundOpacity = Math.max(0.0f, Math.min(1.0f, this.backgroundOpacity));
		}
		if (Float.isNaN(this.hudScale) || Float.isInfinite(this.hudScale)) {
			this.hudScale = 1.0f;
		} else {
			this.hudScale = Math.max(0.5f, Math.min(2.0f, this.hudScale));
		}
	}

	private void sanitizeModuleOrder() {
		LinkedHashSet<HudModuleId> unique = new LinkedHashSet<>();
		if (this.moduleOrder != null) {
			for (HudModuleId id : this.moduleOrder) {
				if (id != null) {
					unique.add(id);
				}
			}
		}
		for (HudModuleId id : HudModuleId.values()) {
			unique.add(id);
		}
		this.moduleOrder = new ArrayList<>(unique);
	}

	public void resetToDefaults() {
		ModConfig defaults = new ModConfig();
		this.hudEnabled = defaults.hudEnabled;
		this.displayMode = defaults.displayMode;
		this.uiTheme = defaults.uiTheme;
		this.frameless = defaults.frameless;
		this.backgroundOpacity = defaults.backgroundOpacity;
		this.hudScale = defaults.hudScale;
		this.anchor = defaults.anchor;
		this.offsetX = defaults.offsetX;
		this.offsetY = defaults.offsetY;
		this.layoutFlow = defaults.layoutFlow;
		this.weatherStyle = defaults.weatherStyle;
		this.dayStyle = defaults.dayStyle;
		this.sleepStyle = defaults.sleepStyle;
		this.phantomStyle = defaults.phantomStyle;
		this.moonStyle = defaults.moonStyle;
		this.biomeStyle = defaults.biomeStyle;
		this.moduleOrder = new ArrayList<>(defaults.moduleOrder);
		this.showWeatherLabel = defaults.showWeatherLabel;
		this.showTime = defaults.showTime;
		this.use24HourClock = defaults.use24HourClock;
		this.showMoonPhase = defaults.showMoonPhase;
		this.showSleepIndicator = defaults.showSleepIndicator;
		this.showBiome = defaults.showBiome;
		this.showPhantomTimer = defaults.showPhantomTimer;
		this.showForecast = defaults.showForecast;
		this.hideInDebugScreen = defaults.hideInDebugScreen;
		this.hideInOtherDimensions = defaults.hideInOtherDimensions;
	}
}
