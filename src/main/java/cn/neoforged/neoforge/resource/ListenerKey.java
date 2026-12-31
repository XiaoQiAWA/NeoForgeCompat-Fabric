package cn.neoforged.neoforge.resource;

import com.google.common.collect.MapMaker;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.resources.Identifier;

/** NeoForge 兼容层：重载监听器的稳定标识键。 */
public final class ListenerKey<T> {
    private static final ConcurrentMap<Identifier, ListenerKey<?>> VALUES = new MapMaker().weakValues().makeMap();

    private final Identifier listenerId;

    @SuppressWarnings("unchecked")
    public static <T> ListenerKey<T> create(Identifier listenerId) {
        return (ListenerKey<T>) VALUES.computeIfAbsent(listenerId, ListenerKey::new);
    }

    private ListenerKey(Identifier listenerId) {
        this.listenerId = listenerId;
    }

    public Identifier getListenerId() {
        return this.listenerId;
    }

    @Override
    public String toString() {
        return this.listenerId.toString();
    }
}