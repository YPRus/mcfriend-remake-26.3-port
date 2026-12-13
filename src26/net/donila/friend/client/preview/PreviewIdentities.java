package net.donila.friend.client.preview;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.world.entity.Entity;

/**
 * Identity assignment for detached preview entities.
 *
 * <p>26.3 requires every entity to carry a non-zero id: {@code Entity#getId()} throws
 * "Tried to access entity ID before ID assignment" when the field is still {@code 0}, and the
 * render-state extraction path reads it (for example {@code ItemModelResolver#updateForLiving}
 * seeds per-entity item jitter from it). Entities created through
 * {@code EntityType#create(Level, EntityCreationRequest)} without being added to a level never get
 * an id, so GUI previews, the Borya window copies and the inventory doll crash as soon as they are
 * extracted.
 *
 * <p>Preview entities must not enter the world just to obtain an id, so they are given ids from a
 * private negative range: real client entities only receive positive ids from the server, which
 * makes a collision impossible, and the decreasing counter keeps every preview distinct from the
 * others. The value is stable for the lifetime of the entity, which is what the render-state code
 * expects.
 */
public final class PreviewIdentities {
    private static final AtomicInteger СЛЕДУЮЩИЙ = new AtomicInteger(-1);

    private PreviewIdentities() {}

    /**
     * Identity tracking of the entities that already received an id.
     *
     * <p>{@link java.util.WeakHashMap} cannot be used here: it hashes the key, and 26.3
     * {@code Entity#hashCode()} delegates to {@code Entity#getId()}, which is exactly the call that
     * throws for a not-yet-numbered entity (that was the camera crash of 17:04). The list compares
     * references only and holds weak references so previews are still collectable.
     */
    private static final java.util.List<java.lang.ref.WeakReference<Entity>> ГОТОВЫЕ = new java.util.ArrayList<>();

    /**
     * Assigns an id once per entity. Safe to call every frame: entities created by the window/npc
     * mirrors are re-extracted each frame, and re-assigning would change the id continuously.
     */
    public static <T extends Entity> T обеспечить(T entity) {
        if (entity == null) {
            return null;
        }
        synchronized (ГОТОВЫЕ) {
            ГОТОВЫЕ.removeIf(ссылка -> ссылка.get() == null);
            for (java.lang.ref.WeakReference<Entity> ссылка : ГОТОВЫЕ) {
                if (ссылка.get() == entity) {
                    return entity;
                }
            }
            entity.setId(СЛЕДУЮЩИЙ.getAndDecrement());
            ГОТОВЫЕ.add(new java.lang.ref.WeakReference<Entity>(entity));
        }
        return entity;
    }

    /** Assigns a fresh detached id and returns the same entity for chaining. */
    public static <T extends Entity> T подготовить(T entity) {
        if (entity != null) {
            entity.setId(СЛЕДУЮЩИЙ.getAndDecrement());
        }
        return entity;
    }
}