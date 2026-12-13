package net.donila.friend.forge;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Временный доступ к встроенным реестрам: Fabric-код делает Registry.register
 * в статических инициализаторах, а Forge замораживает реестры раньше @Mod.
 * Снимаем флаг frozen на время инициализации и возвращаем его обратно.
 */
public final class RegistryAccessHack {
    private static final Field FROZEN;
    private static Field wrapperFrozen;
    private static Field wrapperLocked;

    static {
        Field f = null;
        try {
            f = net.minecraft.core.MappedRegistry.class.getDeclaredField("frozen");
            f.setAccessible(true);
        } catch (Throwable t) {
            McFriendForge.LOGGER.error("Боря: не найти поле frozen", t);
        }
        FROZEN = f;
        try {
            Class<?> wrapper = Class.forName("net.minecraftforge.registries.NamespacedWrapper");
            wrapperFrozen = wrapper.getDeclaredField("frozen");
            wrapperFrozen.setAccessible(true);
            wrapperLocked = wrapper.getDeclaredField("locked");
            wrapperLocked.setAccessible(true);
        } catch (Throwable ignored) {
        }
    }

    public static List<net.minecraft.core.MappedRegistry<?>> unfreeze() {
        List<net.minecraft.core.MappedRegistry<?>> out = new ArrayList<>();
        if (FROZEN == null) return out;
        for (Field field : net.minecraft.core.registries.BuiltInRegistries.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) continue;
            if (!net.minecraft.core.Registry.class.isAssignableFrom(field.getType())) continue;
            try {
                field.setAccessible(true);
                Object value = field.get(null);
                if (value instanceof net.minecraft.core.MappedRegistry<?> registry) {
                    FROZEN.setBoolean(registry, false);
                    if (wrapperFrozen != null && wrapperFrozen.getDeclaringClass().isInstance(registry)) {
                        wrapperFrozen.setBoolean(registry, false);
                        wrapperLocked.setBoolean(registry, false);
                    }
                    out.add(registry);
                }
            } catch (Throwable ignored) {
            }
        }
        for (var r : out) {
            if (r == net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
                try { McFriendForge.LOGGER.info("Боря: ENTITY_TYPE frozen после снятия={}", FROZEN.getBoolean(r)); }
                catch (Throwable ignored) {}
            }
        }
        McFriendForge.LOGGER.info("Боря: разморожено реестров: {}", out.size());
        return out;
    }

    public static void refreeze(List<net.minecraft.core.MappedRegistry<?>> registries) {
        if (FROZEN == null) return;
        for (var registry : registries) {
            try {
                FROZEN.setBoolean(registry, true);
                if (wrapperFrozen != null && wrapperFrozen.getDeclaringClass().isInstance(registry)) {
                    wrapperFrozen.setBoolean(registry, true);
                    wrapperLocked.setBoolean(registry, true);
                }
            } catch (Throwable ignored) {}
        }
        McFriendForge.LOGGER.info("Боря: реестры снова заморожены: {}", registries.size());
    }

    private RegistryAccessHack() {}
}
