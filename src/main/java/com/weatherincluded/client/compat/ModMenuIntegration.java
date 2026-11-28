package com.weatherincluded.client.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.weatherincluded.client.ui.WeatherConfigScreen;

/**
 * Mod Menu configuration screen integration for Weather Included.
 */
public final class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return WeatherConfigScreen::new;
	}
}
