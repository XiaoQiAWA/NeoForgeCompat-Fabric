package cn.neoforged.neoforge.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

import javax.annotation.Nullable;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Holder for capability listeners associated to a level.
 */
public class CapabilityListenerHolder {
    /**
     * Map of chunk pos -> block pos -> listeners map.
     *
     * <p>We have a two-level map to efficiently invalidate entire chunks at once.
     */
    private final Map<Long, Map<Long, Set<ListenerReference>>> byChunkThenBlock = new HashMap<>();
    /**
     * Reference queue for the listener references.
     */
    private final ReferenceQueue<ICapabilityInvalidationListener> queue = new ReferenceQueue<>();

    /**
     * Adds a listener.
     */
    public void addListener(BlockPos pos, ICapabilityInvalidationListener listener) {
        pos = pos.immutable();
        var chunkHolder = byChunkThenBlock.computeIfAbsent(ChunkPos.pack(pos), l -> new HashMap<>());
        var listenersSet = chunkHolder.computeIfAbsent(pos.asLong(), l -> new HashSet<>());

        var reference = new ListenerReference(queue, pos, listener);
        if (!listenersSet.add(reference)) {
            // Clear the reference immediately if it was a duplicate.
            reference.clear();
        }
    }

    /**
     * Invalidates listeners at a specific block position.
     */
    public void invalidatePos(BlockPos pos) {
        var chunkHolder = byChunkThenBlock.get(ChunkPos.pack(pos));
        if (chunkHolder != null) {
            var caches = chunkHolder.get(pos.asLong());
            if (caches != null)
                invalidateList(caches);
        }
    }

    /**
     * Invalidates listeners at a specific chunk position.
     */
    public void invalidateChunk(ChunkPos chunkPos) {
        var chunkHolder = byChunkThenBlock.get(chunkPos.pack());
        if (chunkHolder != null) {
            for (var caches : chunkHolder.values())
                invalidateList(caches);
        }
    }

    private void invalidateList(Set<ListenerReference> caches) {
        caches.removeIf(ref -> {
            var listener = ref.get();
            return listener == null || !listener.onInvalidate();
        });
    }

    /**
     * Poll the reference queue, and remove garbage-collected listener references entries from {@link #byChunkThenBlock}.
     */
    public void clean() {
        while (true) {
            ListenerReference ref = (ListenerReference) queue.poll();
            if (ref == null)
                return;

            var chunkHolder = byChunkThenBlock.get(ChunkPos.pack(ref.pos));
            if (chunkHolder == null)
                continue;

            var set = chunkHolder.get(ref.pos.asLong());
            if (set == null)
                continue;
            boolean removed = set.remove(ref);

            if (removed && set.isEmpty()) {
                chunkHolder.remove(ref.pos.asLong());
                if (chunkHolder.isEmpty()) {
                    byChunkThenBlock.remove(ChunkPos.pack(ref.pos));
                }
            }
        }
    }

    private static class ListenerReference extends WeakReference<ICapabilityInvalidationListener> {
        private final BlockPos pos;
        private final int listenerHashCode;

        private ListenerReference(ReferenceQueue<ICapabilityInvalidationListener> queue, BlockPos pos, ICapabilityInvalidationListener listener) {
            super(listener, queue);
            this.pos = pos;
            this.listenerHashCode = System.identityHashCode(listener);
        }

        @Override
        public boolean equals(@Nullable Object obj) {
            if (obj instanceof ListenerReference otherRef) {
                return otherRef.listenerHashCode == listenerHashCode && otherRef.get() == get();
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return listenerHashCode;
        }
    }
}