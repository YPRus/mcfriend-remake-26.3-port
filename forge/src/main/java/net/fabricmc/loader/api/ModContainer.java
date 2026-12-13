package net.fabricmc.loader.api;

import net.fabricmc.loader.api.metadata.ModMetadata;
import java.util.Optional;

public interface ModContainer {
    Optional<ModMetadata> getMetadata();
}
