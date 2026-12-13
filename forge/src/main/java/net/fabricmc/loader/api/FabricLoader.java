package net.fabricmc.loader.api;

import net.fabricmc.api.EnvType;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;
import java.util.Optional;

/** Minimal shim Implementing the small part of FabricLoader used by mcfriend. */
public final class FabricLoader {
    private static final FabricLoader INSTANCE = new FabricLoader();
    private static final ModContainer CONTAINER = () -> Optional.of(() -> () -> "1.0.0");

    private FabricLoader() {}

    public static FabricLoader getInstance() { return INSTANCE; }

    public Path getConfigDir() { return FMLPaths.CONFIGDIR.get(); }
    public Path getGameDir() { return FMLPaths.GAMEDIR.get(); }
    public EnvType getEnvironmentType() { return FMLEnvironment.dist.isClient() ? EnvType.CLIENT : EnvType.SERVER; }
    public boolean isDevelopmentEnvironment() { return false; }
    public Optional<ModContainer> getModContainer(String id) {
        return "mcfriend".equals(id) ? Optional.of(CONTAINER) : Optional.empty();
    }
}
