package com.weatherincluded.network;

import com.weatherincluded.core.WeatherForecast;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;*/
//? }

/**
 * Optional S2C payload carrying Overworld weather countdown timers for the forecast line.
 */
public record WeatherForecastPayload(
	boolean raining,
	boolean thundering,
	int clearWeatherTicks,
	int rainTicks,
	int thunderTicks
) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<WeatherForecastPayload> TYPE = new CustomPacketPayload.Type<>(
		//? if >=1.21.11 {
		Identifier.fromNamespaceAndPath("weather_included", "weather_forecast")
		//? } else {
		/*ResourceLocation.fromNamespaceAndPath("weather_included", "weather_forecast")*/
		//? }
	);

	public static final StreamCodec<FriendlyByteBuf, WeatherForecastPayload> STREAM_CODEC = StreamCodec.of(
		(buf, payload) -> {
			buf.writeBoolean(payload.raining);
			buf.writeBoolean(payload.thundering);
			buf.writeVarInt(Math.max(0, payload.clearWeatherTicks));
			buf.writeVarInt(Math.max(0, payload.rainTicks));
			buf.writeVarInt(Math.max(0, payload.thunderTicks));
		},
		buf -> new WeatherForecastPayload(
			buf.readBoolean(),
			buf.readBoolean(),
			buf.readVarInt(),
			buf.readVarInt(),
			buf.readVarInt()
		)
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public WeatherForecast toForecast() {
		return new WeatherForecast(
			true,
			this.raining,
			this.thundering,
			this.clearWeatherTicks,
			this.rainTicks,
			this.thunderTicks
		);
	}
}
