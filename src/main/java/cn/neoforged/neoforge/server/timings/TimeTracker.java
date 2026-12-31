package cn.neoforged.neoforge.server.timings;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.MapMaker;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 协助收集方块实体与实体 tick 耗时数据的工具类。 */
public class TimeTracker<T> {
    /** 方块实体更新的计时器。 */
    public static final TimeTracker<BlockEntity> BLOCK_ENTITY_UPDATE = new TimeTracker<>();
    /** 实体更新的计时器。 */
    public static final TimeTracker<Entity> ENTITY_UPDATE = new TimeTracker<>();

    private boolean enabled;
    private int trackingDuration;
    private Map<T, int[]> timings = new MapMaker().weakKeys().makeMap();
    private WeakReference<T> currentlyTracking;
    private long trackTime;
    private long timing;

    /** @return 本计时器收集到的不可变计时数据列表 */
    public ImmutableList<ObjectTimings<T>> getTimingData() {
        ImmutableList.Builder<ObjectTimings<T>> builder = ImmutableList.builder();

        for (Map.Entry<T, int[]> entry : timings.entrySet()) {
            builder.add(new ObjectTimings<>(entry.getKey(), Arrays.copyOfRange(entry.getValue(), 0, 99)));
        }
        return builder.build();
    }

    /** 重置计时器（清空数据并停止进行中的计时）。 */
    public void reset() {
        enabled = false;
        trackTime = 0;
        timings.clear();
    }

    /** 结束对当前对象的计时。 */
    public void trackEnd(T tracking) {
        if (!enabled)
            return;
        this.trackEnd(tracking, System.nanoTime());
    }

    /** 开始记录计时数据，持续 duration 秒。 */
    public void enable(int duration) {
        this.trackingDuration = duration;
        this.enabled = true;
    }

    /** 开始对指定对象计时。 */
    public void trackStart(T toTrack) {
        if (!enabled)
            return;
        this.trackStart(toTrack, System.nanoTime());
    }

    private void trackEnd(T object, long nanoTime) {
        if (currentlyTracking == null || currentlyTracking.get() != object) {
            currentlyTracking = null;
            return;
        }
        int[] timings = this.timings.computeIfAbsent(object, k -> new int[101]);
        int idx = timings[100] = (timings[100] + 1) % 100;
        timings[idx] = (int) (nanoTime - timing);
    }

    private void trackStart(T toTrack, long nanoTime) {
        if (trackTime == 0) {
            trackTime = nanoTime;
        } else if (trackTime + TimeUnit.NANOSECONDS.convert(trackingDuration, TimeUnit.SECONDS) < nanoTime) {
            enabled = false;
            trackTime = 0;
        }

        currentlyTracking = new WeakReference<>(toTrack);
        timing = nanoTime;
    }
}