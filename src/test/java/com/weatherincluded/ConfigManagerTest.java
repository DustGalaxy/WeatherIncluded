package com.weatherincluded;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.weatherincluded.config.ConfigManager;
import com.weatherincluded.config.ModConfig;
import com.weatherincluded.config.UiTheme;
import com.weatherincluded.core.HudAnchor;
import com.weatherincluded.core.HudBiomeStyle;
import com.weatherincluded.core.HudDayStyle;
import com.weatherincluded.core.HudDisplayMode;
import com.weatherincluded.core.HudLayoutFlow;
import com.weatherincluded.core.HudModuleId;
import com.weatherincluded.core.HudWeatherStyle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigManagerTest {
	@Test
	void roundTripsPreferencesAndClampsInvalidValues(@TempDir Path tempDir) {
		Path cfgPath = tempDir.resolve("nested/weather_included.json");
		ConfigManager writer = new ConfigManager(cfgPath);
		writer.config().hudEnabled = false;
		writer.config().applyPreset(HudDisplayMode.COMPACT_BADGE);
		writer.config().uiTheme = UiTheme.CLASSIC_MC;
		writer.config().frameless = true;
		writer.config().backgroundOpacity = 5.0f;
		writer.config().hudScale = 0.1f;
		writer.config().anchor = HudAnchor.CUSTOM;
		writer.config().offsetX = 123;
		writer.config().offsetY = 77;
		writer.config().dayStyle = HudDayStyle.HASH;
		writer.config().biomeStyle = HudBiomeStyle.ICON_ONLY;
		writer.config().showForecast = false;
		assertTrue(writer.config().moveModule(HudModuleId.DAY, -1));
		writer.save();

		assertTrue(Files.exists(cfgPath));

		ConfigManager reader = new ConfigManager(cfgPath);
		reader.load();
		ModConfig loaded = reader.config();
		assertFalse(loaded.hudEnabled);
		assertEquals(HudDisplayMode.CUSTOM, loaded.displayMode);
		assertEquals(HudLayoutFlow.SPLIT_LEFT, loaded.layoutFlow);
		assertEquals(HudWeatherStyle.OVERLAP_BADGE, loaded.weatherStyle);
		assertEquals(HudModuleId.DAY, loaded.moduleOrder.getFirst());
		assertEquals(UiTheme.CLASSIC_MC, loaded.uiTheme);
		assertTrue(loaded.frameless);
		assertEquals(1.0f, loaded.backgroundOpacity);
		assertEquals(0.5f, loaded.hudScale);
		assertEquals(HudAnchor.CUSTOM, loaded.anchor);
		assertEquals(123, loaded.offsetX);
		assertEquals(77, loaded.offsetY);
		assertEquals(HudDayStyle.HASH, loaded.dayStyle);
		assertEquals(HudBiomeStyle.ICON_ONLY, loaded.biomeStyle);
		assertTrue(loaded.showBiome);
		assertFalse(loaded.showForecast);
	}

	@Test
	void fallsBackSafelyOnCorruptJsonAndDeduplicatesModules(@TempDir Path tempDir) throws Exception {
		Path cfgPath = tempDir.resolve("weather_included.json");
		Files.writeString(cfgPath, "{ broken json");

		ConfigManager manager = new ConfigManager(cfgPath);
		manager.load();
		assertTrue(manager.config().hudEnabled);
		assertEquals(HudDisplayMode.FORECAST_CHIPS, manager.config().displayMode);
		assertEquals(UiTheme.DARK_SLATE, manager.config().uiTheme);
		assertEquals(HudAnchor.TOP_LEFT, manager.config().anchor);
		assertFalse(manager.config().showTime);
		assertEquals(List.of(HudModuleId.values()).size(), manager.config().moduleOrder.size());
	}
}
