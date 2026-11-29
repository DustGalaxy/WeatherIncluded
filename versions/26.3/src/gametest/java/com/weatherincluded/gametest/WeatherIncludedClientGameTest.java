package com.weatherincluded.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import com.weatherincluded.client.WeatherIncludedClientMod;
import com.weatherincluded.client.ui.WeatherConfigScreen;
import com.weatherincluded.client.ui.WeatherConfigScreen.BuilderTab;
import com.weatherincluded.client.ui.WeatherConfigScreen.ScreenMode;
import com.weatherincluded.config.ModConfig;
import com.weatherincluded.config.UiTheme;
import com.weatherincluded.core.HudDisplayMode;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.TestInput;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Automated in-game Client GameTest for Weather Included v1.1 verifying modular HUD presets,
 * dark-outlined icons across themes, Draft C Atmospheric Split dashboard, and modular HUD Builder.
 */
@SuppressWarnings("UnstableApiUsage")
public final class WeatherIncludedClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksRender();

			context.runOnClient(mc -> {
				mc.getWindow().setWindowed(1280, 720);
				mc.options.guiScale().set(3);
				mc.resizeGui();
				ModConfig cfg = WeatherIncludedClientMod.config();
				cfg.resetToDefaults();
				WeatherIncludedClientMod.applyAndSaveTheme(UiTheme.DARK_SLATE);
			});
			context.waitTicks(4);

			// 1. Default FORECAST_CHIPS preset on Dark Slate
			context.waitTicks(12);
			captureClean(context, "01-hud-forecast-chips");

			// 2. COMPACT_BADGE preset with server rain forecast active
			singleplayer.getServer().runOnServer(server ->
				server.setWeatherParameters(0, 6000, true, false)
			);
			context.runOnClient(mc -> {
				WeatherIncludedClientMod.config().applyPreset(HudDisplayMode.COMPACT_BADGE);
				WeatherIncludedClientMod.configManager().save();
			});
			context.waitTicks(8);
			captureClean(context, "02-hud-compact-badge");

			// 3. HYBRID_PILL on LIGHT_PAPER to verify dark icon outlines & single-row divider spacing
			context.runOnClient(mc -> {
				WeatherIncludedClientMod.config().applyPreset(HudDisplayMode.HYBRID_PILL);
				WeatherIncludedClientMod.applyAndSaveTheme(UiTheme.LIGHT_PAPER);
			});
			context.waitTicks(4);
			captureClean(context, "03-hud-hybrid-pill-light");

			// 4. Open Draft C Atmospheric Split Weather App (Dark Slate)
			context.runOnClient(mc -> {
				WeatherIncludedClientMod.config().applyPreset(HudDisplayMode.FORECAST_CHIPS);
				WeatherIncludedClientMod.applyAndSaveTheme(UiTheme.DARK_SLATE);
				mc.setScreenAndShow(new WeatherConfigScreen(null, ScreenMode.WEATHER_APP));
			});
			context.waitForScreen(WeatherConfigScreen.class);
			context.waitTicks(4);

			TestInput input = context.getInput();
			int guiScale = context.computeOnClient(mc -> mc.getWindow().getGuiScale());
			input.setCursorPos(10.0 * guiScale, 10.0 * guiScale);
			context.waitTicks(2);
			captureClean(context, "04-dashboard-split-dark-slate");

			// 5. Switch Draft C Dashboard to Classic MC theme
			context.runOnClient(mc -> WeatherIncludedClientMod.applyAndSaveTheme(UiTheme.CLASSIC_MC));
			context.waitTicks(2);
			captureClean(context, "05-dashboard-split-classic-mc");

			// 6. Switch to Modular HUD Builder -> Parts & Order tab (Dark Slate)
			context.runOnClient(mc -> {
				WeatherIncludedClientMod.applyAndSaveTheme(UiTheme.DARK_SLATE);
				if (mc.gui.screen() instanceof WeatherConfigScreen screen) {
					screen.switchBuilderTab(BuilderTab.MODULES);
				}
			});
			context.waitTicks(3);
			captureClean(context, "06-hud-editor-parts-dark-slate");

			// 7. HUD Builder -> Presets tab on Light Paper with COMPACT_BADGE preview
			context.runOnClient(mc -> {
				WeatherIncludedClientMod.applyAndSaveTheme(UiTheme.LIGHT_PAPER);
				WeatherIncludedClientMod.config().applyPreset(HudDisplayMode.COMPACT_BADGE);
				if (mc.gui.screen() instanceof WeatherConfigScreen screen) {
					screen.switchBuilderTab(BuilderTab.PRESETS);
				}
			});
			context.waitTicks(3);
			captureClean(context, "07-hud-editor-presets-light-paper");

			// Cleanup & close
			context.runOnClient(mc -> {
				WeatherIncludedClientMod.config().resetToDefaults();
				WeatherIncludedClientMod.applyAndSaveTheme(UiTheme.DARK_SLATE);
			});
			input.pressKey(InputConstants.KEY_ESCAPE);
			context.waitTicks(2);
		}
	}

	private static void captureClean(ClientGameTestContext context, String name) {
		context.runOnClient(mc -> mc.gui.toastManager().clear());
		context.waitTicks(1);
		context.runOnClient(mc -> mc.gui.toastManager().clear());
		context.takeScreenshot(name);
	}
}
