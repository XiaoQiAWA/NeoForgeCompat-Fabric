package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import net.minecraft.client.Camera;

/**
 * NeoForge 兼容层：第三人称视角下相机与玩家最大距离的钩子事件。
 *
 * <p>事件触发后原版才会根据玩家周围方块进行射线收拢。</p>
 */
public class CalculateDetachedCameraDistanceEvent extends Event {
    private final Camera camera;
    private final boolean cameraFlipped;
    private final float entityScale;
    private final float entityDistance;
    private final float vehicleEntityScale;
    private final float vehicleEntityDistance;

    private float distance;

    public CalculateDetachedCameraDistanceEvent(Camera camera, boolean cameraFlipped, float entityScale, float entityDistance, float vehicleEntityScale, float vehicleDistance) {
        this.camera = camera;
        this.cameraFlipped = cameraFlipped;
        this.entityScale = entityScale;
        this.entityDistance = entityDistance;
        this.vehicleEntityScale = vehicleEntityScale;
        this.vehicleEntityDistance = vehicleDistance;
        this.distance = Math.max(entityScale * entityDistance, vehicleEntityScale * vehicleDistance);
    }

    /** {@return 相机实例} */
    public Camera getCamera() {
        return camera;
    }

    /** {@return 相机是否翻转（朝后而非朝前）} */
    public boolean isCameraFlipped() {
        return cameraFlipped;
    }

    /** {@return 应用到 {@link #getEntityDistance()} 的缩放系数，取决于相机实体的大小} */
    public float getEntityScalingFactor() {
        return entityScale;
    }

    /** {@return 相机实体提供的未缩放距离} */
    public float getEntityDistance() {
        return entityDistance;
    }

    /** {@return 应用到 {@link #getVehicleEntityDistance()} 的缩放系数，取决于所骑载具的大小} */
    public float getVehicleEntityScalingFactor() {
        return vehicleEntityScale;
    }

    /** {@return 所骑载具提供的未缩放距离（若无载具则无意义）} */
    public float getVehicleEntityDistance() {
        return vehicleEntityDistance;
    }

    /** {@return 相机到相机实体的最终距离} */
    public float getDistance() {
        return distance;
    }

    /** 设置相机到相机实体的最终距离。 */
    public void setDistance(float distance) {
        this.distance = distance;
    }
}
