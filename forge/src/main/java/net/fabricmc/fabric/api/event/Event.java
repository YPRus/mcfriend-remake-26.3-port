package net.fabricmc.fabric.api.event;

import java.util.List;
import java.util.function.Consumer;

/** A Fabric-style event that simply appends listeners to a queue. */
public interface Event<T> {
    void register(T listener);

    final class Impl<T> implements Event<T> {
        private final List<T> listeners;
        public Impl(List<T> listeners) { this.listeners = listeners; }
        @Override public void register(T listener) { listeners.add(listener); }
    }

    static <T> Event<T> of(List<T> listeners) { return new Impl<>(listeners); }
}
