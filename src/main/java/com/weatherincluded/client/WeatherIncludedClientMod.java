package com.weatherincluded.client;

import com.weatherincluded.WeatherIncludedMod;
import com.weatherincluded.client.compat.McCompat;
import com.weatherincluded.client.hud.WeatherHudRenderer;
import com.weatherincluded.client.ui.WeatherConfigScreen;
import com.weatherincluded.client.ui.slate.SlateTheme;
import com.weatherincluded.config.ConfigManager;
import com.weatherincluded.config.ModConfig;
import com.weatherincluded.config.UiTheme;
import com.weatherincluded.network.WeatherForecastPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Client entrypoint for Weather Included: HUD rendering, config screen, keybind,
 * client command, and optional forecast receiver.
 */
public final class WeatherIncludedClientMod implements ClientModInitializer {
	private static ConfigManager configManager;
	private static final WeatherStateTracker TRACKER = new WeatherStateTracker();
	private static KeyMapping openConfigKey;

	@Override
	public void onInitializeClient() {
		configManager = ConfigManager.createDefault();
		SlateTheme.apply(configManager.config().uiTheme);

		openConfigKey = McCompat.registerOpenConfigKey();

		ClientPlayNetworking.registerGlobalReceiver(WeatherForecastPayload.TYPE, (payload, context) ->
			context.client().execute(() -> TRACKER.onForecastReceived(payload))
		);

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> TRACKER.onDisconnect());

		McCompat.registerClientTick(mc -> {
			TRACKER.tick(mc);
			while (openConfigKey.consumeClick()) {
				openConfigScreen(mc);
			}
		});

		McCompat.registerWeatherHudCommand(WeatherIncludedClientMod::openConfigScreen);

		McCompat.registerHudRenderer(graphics -> {
			Minecraft mc = Minecraft.getInstance();
			ModConfig cfg = config();
			if (McCompat.currentScreen(mc) instanceof WeatherConfigScreen) {
				return;
			}
			if (WeatherHudRenderer.shouldRenderInWorld(mc, cfg, TRACKER.snapshot())) {
				WeatherHudRenderer.renderLive(graphics, mc, TRACKER.snapshot(), cfg);
			}
		});

		WeatherIncludedMod.LOGGER.info("Initialized Weather Included client");
	}

	public static ConfigManager configManager() {
		if (configManager == null) {
			configManager = ConfigManager.createDefault();
		}
		return configManager;
	}

	public static ModConfig config() {
		return configManager().config();
	}

	public static WeatherStateTracker tracker() {
		return TRACKER;
	}

	public static void applyAndSaveTheme(UiTheme theme) {
		SlateTheme.apply(theme);
		config().uiTheme = theme;
		configManager().save();
	}

	private static void openConfigScreen(Minecraft mc) {
		McCompat.setScreen(mc, new WeatherConfigScreen(McCompat.currentScreen(mc)));
	}
}
