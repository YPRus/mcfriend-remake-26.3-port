package net.donila.friend.data;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.WeatherData;

/** Applies the old four-argument weather command to 26.3 persisted weather data. */
public final class WeatherSupport {
    private WeatherSupport() {}

    /** Matches the former level night test, using the current sky darkness. */
    public static boolean isNight(Level level) {
        return !level.dimensionType().hasFixedTime() && level.getSkyDarken() >= 4;
    }

    public static void setWeather(ServerLevel level, int clearTime, int rainTime,
                                  boolean raining, boolean thundering) {
        WeatherData weather = level.getWeatherData();
        weather.setClearWeatherTime(clearTime);
        weather.setRainTime(rainTime);
        weather.setThunderTime(rainTime);
        weather.setRaining(raining);
        weather.setThundering(thundering);
    }
}
