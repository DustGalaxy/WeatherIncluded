package com.weatherincluded;

import com.weatherincluded.network.WeatherForecastPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
//? if >=26.1 {
import net.minecraft.world.level.saveddata.WeatherData;
//? } else {
/*import net.minecraft.world.level.storage.ServerLevelData;*/
//? }
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entrypoint for Weather Included; registers the optional S2C weather forecast packet
 * and broadcasts Overworld weather timers to connected clients that have the mod installed.
 */
public final class WeatherIncludedMod implements ModInitializer {
	public static final String MOD_ID = "weather_included";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final int SYNC_INTERVAL_TICKS = 40;
	private int tickCounter = 0;
	private boolean lastRaining = false;
	private boolean lastThundering = false;

	@Override
	public void onInitialize() {
		//? if >=26.1 {
		PayloadTypeRegistry.clientboundPlay().register(WeatherForecastPayload.TYPE, WeatherForecastPayload.STREAM_CODEC);
		//? } else {
		/*PayloadTypeRegistry.playS2C().register(WeatherForecastPayload.TYPE, WeatherForecastPayload.STREAM_CODEC);*/
		//? }

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer player = handler.player;
			if (ServerPlayNetworking.canSend(player, WeatherForecastPayload.TYPE)) {
				ServerPlayNetworking.send(player, readForecast(server.overworld()));
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(this::onEndServerTick);
		LOGGER.info("Initialized Weather Included common networking");
	}

	private void onEndServerTick(MinecraftServer server) {
		ServerLevel overworld = server.overworld();
		WeatherForecastPayload payload = readForecast(overworld);
		boolean weatherChanged = payload.raining() != this.lastRaining || payload.thundering() != this.lastThundering;
		this.lastRaining = payload.raining();
		this.lastThundering = payload.thundering();
		this.tickCounter++;

		if (!weatherChanged && this.tickCounter < SYNC_INTERVAL_TICKS) {
			return;
		}
		this.tickCounter = 0;

		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (ServerPlayNetworking.canSend(player, WeatherForecastPayload.TYPE)) {
				ServerPlayNetworking.send(player, payload);
			}
		}
	}

	private static WeatherForecastPayload readForecast(ServerLevel overworld) {
		//? if >=26.1 {
		WeatherData data = overworld.getWeatherData();
		return new WeatherForecastPayload(
			data.isRaining(),
			data.isThundering(),
			data.getClearWeatherTime(),
			data.getRainTime(),
			data.getThunderTime()
		);
		//? } else {
		/*ServerLevelData data = (ServerLevelData) overworld.getLevelData();
		return new WeatherForecastPayload(
			data.isRaining(),
			data.isThundering(),
			data.getClearWeatherTime(),
			data.getRainTime(),
			data.getThunderTime()
		);*/
		//? }
	}
}
