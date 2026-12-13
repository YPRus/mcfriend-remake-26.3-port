/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.diary;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public final class When {
    private When() {
    }

    public static String словами(Level мир, BlockPos где) {
        String пора = When.пора(мир.getDefaultClockTime());
        String погода = When.погода(мир, где);
        return погода.isEmpty() ? пора : пора + ", " + погода;
    }

    public static String пора(long часы) {
        long т = Math.floorMod(часы, 24000L);
        if (т < 500L || т >= 23000L) {
            return "рассвет";
        }
        if (т < 4000L) {
            return "утро";
        }
        if (т < 5500L) {
            return "почти день";
        }
        if (т < 7500L) {
            return "день";
        }
        if (т < 10500L) {
            return "вторая половина дня";
        }
        if (т < 13000L) {
            return "вечер";
        }
        return т < 22000L ? "ночь" : "перед рассветом";
    }

    static String погода(Level мир, BlockPos где) {
        if (!мир.isRaining()) {
            return "";
        }
        Biome.Precipitation осадки = ((Biome)мир.getBiome(где).value()).getPrecipitationAt(где, мир.getSeaLevel());
        if (осадки == Biome.Precipitation.NONE) {
            return "";
        }
        if (осадки == Biome.Precipitation.SNOW) {
            return "снег";
        }
        return мир.isThundering() ? "гроза" : "дождь";
    }
}

