package com.weatherincluded.client;

import com.weatherincluded.client.compat.McCompat;
import com.weatherincluded.core.BiomeIconId;
import com.weatherincluded.core.DimensionKind;
import com.weatherincluded.core.MoonPhase;
import com.weatherincluded.core.PrecipitationKind;
import com.weatherincluded.core.WeatherCalculator;
import com.weatherincluded.core.WeatherCondition;
import com.weatherincluded.core.WeatherForecast;
import com.weatherincluded.core.WeatherSnapshot;
import com.weatherincluded.network.WeatherForecastPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.stats.Stats;

/**
 * Tracks client weather, lunar phase, time, sleep readiness, phantom rest timer
 * (synced safely via vanilla stats requests), and optional server weather forecast.
 */
public final class WeatherStateTracker {
	private static final int STATS_SYNC_INTERVAL_TICKS = 600;

	private WeatherSnapshot snapshot = WeatherSnapshot.SAMPLE_CLEAR;
	private WeatherForecast forecast = WeatherForecast.UNAVAILABLE;
	private int cachedTimeSinceRest = -1;
	private int statsSyncCooldown = 0;
	private boolean wasSleeping = false;

	public WeatherSnapshot snapshot() {
		return this.snapshot;
	}

	public void onForecastReceived(WeatherForecastPayload payload) {
		this.forecast = payload.toForecast();
	}

	public void onDisconnect() {
		this.forecast = WeatherForecast.UNAVAILABLE;
		this.cachedTimeSinceRest = -1;
		this.statsSyncCooldown = 0;
		this.wasSleeping = false;
		this.snapshot = WeatherSnapshot.SAMPLE_CLEAR;
	}

	public void tick(Minecraft mc) {
		ClientLevel level = mc.level;
		LocalPlayer player = mc.player;
		if (level == null || player == null) {
			return;
		}

		if (this.forecast.available()) {
			this.forecast = this.forecast.tickDown();
		}

		syncPhantomStat(mc, player);

		DimensionKind dim = McCompat.dimensionKind(level);
		BlockPos pos = player.blockPosition();
		PrecipitationKind localPrecip = dim == DimensionKind.OVERWORLD
			? McCompat.localPrecipitation(level, pos)
			: PrecipitationKind.NONE;
		int dayTime = McCompat.dayTimeTicks(level);
		int dayNumber = WeatherCalculator.dayNumber(McCompat.totalWorldDayTicks(level));
		boolean night = WeatherCalculator.isNight(dayTime);
		boolean raining = level.isRaining();
		boolean thundering = level.isThundering();
		WeatherCondition condition = WeatherCalculator.resolveCondition(dim, localPrecip, raining, thundering, night);
		MoonPhase moonPhase = MoonPhase.fromIndex(McCompat.moonPhaseIndex(level));
		boolean canSleep = WeatherCalculator.canSleep(dim, dayTime, raining, thundering);
		String biomeName = McCompat.biomeDisplayName(level, pos);
		BiomeIconId biomeIcon = BiomeIconId.resolve(McCompat.biomeKeyPath(level, pos), dim, localPrecip);

		this.snapshot = new WeatherSnapshot(
			condition,
			moonPhase,
			dayTime,
			dayNumber,
			canSleep,
			biomeName,
			biomeIcon,
			dim,
			this.cachedTimeSinceRest,
			this.forecast
		);
	}

	private void syncPhantomStat(Minecraft mc, LocalPlayer player) {
		int statValue = player.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
		boolean sleeping = player.isSleeping();
		boolean wokeUp = this.wasSleeping && !sleeping;
		this.wasSleeping = sleeping;

		if (statValue > 0 || this.cachedTimeSinceRest < 0) {
			if (statValue > 0 || sleeping) {
				this.cachedTimeSinceRest = statValue;
			}
		}

		if (this.cachedTimeSinceRest >= 0 && !mc.isPaused()) {
			this.cachedTimeSinceRest++;
		}

		if (wokeUp) {
			this.cachedTimeSinceRest = 0;
			this.statsSyncCooldown = 0;
		}

		if (this.statsSyncCooldown <= 0) {
			if (mc.getConnection() != null) {
				mc.getConnection().send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
			}
			this.statsSyncCooldown = STATS_SYNC_INTERVAL_TICKS;
		} else {
			this.statsSyncCooldown--;
		}
	}
}
