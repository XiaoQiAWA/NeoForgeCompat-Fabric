package cn.neoforged.neoforge.server.timings;

import java.lang.ref.WeakReference;

/** 汇总 {@link TimeTracker} 对某对象收集的计时数据并做解读。 */
public class ObjectTimings<T> {
    private WeakReference<T> object;

    private int[] rawTimingData;

    public ObjectTimings(T object, int[] rawTimingData) {
        this.object = new WeakReference<T>(object);
        this.rawTimingData = rawTimingData;
    }

    /** @return 计时对应的对象 */
    public WeakReference<T> getObject() {
        return object;
    }

    /** @return 原始计时数据的平均值 */
    public double getAverageTimings() {
        double sum = 0.0;

        for (int data : rawTimingData) {
            sum += data;
        }

        return sum / rawTimingData.length;
    }
}