package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：{@link GameRenderer} 实体视图渲染的钩子事件，用于定制玩家可见的视觉特性。
 *
 * @see RenderFog
 * @see ComputeFogColor
 * @see ComputeCameraAngles
 * @see ComputeFov
 */
public abstract class ViewportEvent extends Event {
    private final GameRenderer renderer;
    private final Camera camera;
    private final float partialTick;

    public ViewportEvent(GameRenderer renderer, Camera camera, float partialTick) {
        this.renderer = renderer;
        this.camera = camera;
        this.partialTick = partialTick;
    }

    /** {@return 游戏渲染器} */
    public GameRenderer getRenderer() {
        return renderer;
    }

    /** {@return 相机信息} */
    public Camera getCamera() {
        return camera;
    }

    /** {@return 部分刻} */
    public float getPartialTick() {
        return partialTick;
    }

    /** <b>渲染</b>自定义雾时触发，平面距离基于玩家渲染距离。 */
    public static class RenderFog extends ViewportEvent {
        @Nullable
        private final FogEnvironment environment;
        private final FogType type;
        private final FogData fogData;

        public RenderFog(@Nullable FogEnvironment environment, FogType type, Camera camera, float partialTicks, FogData fogData) {
            super(Minecraft.getInstance().gameRenderer, camera, partialTicks);
            this.environment = environment;
            this.type = type;
            this.fogData = fogData;
            setFarPlaneDistance(fogData.environmentalEnd);
            setNearPlaneDistance(fogData.environmentalStart);
        }

        /** {@return 所应用的雾环境} */
        @Nullable
        public FogEnvironment getEnvironment() {
            return environment;
        }

        /** {@return 正在渲染的雾类型} */
        public FogType getType() {
            return type;
        }

        /** {@return 雾结束的远平面距离} */
        public float getFarPlaneDistance() {
            return fogData.environmentalEnd;
        }

        /** {@return 雾开始的近平面距离} */
        public float getNearPlaneDistance() {
            return fogData.environmentalStart;
        }

        /** {@return 传递给着色器的雾参数对象（可变）} */
        public FogData getFogData() {
            return fogData;
        }

        /** 设置雾的远平面距离。 */
        public void setFarPlaneDistance(float distance) {
            fogData.environmentalEnd = distance;
        }

        /** 设置雾的近平面距离。 */
        public void setNearPlaneDistance(float distance) {
            fogData.environmentalStart = distance;
        }

        /** 按给定系数缩放雾的远平面距离。 */
        public void scaleFarPlaneDistance(float factor) {
            fogData.environmentalEnd *= factor;
        }

        /** 按给定系数缩放雾的近平面距离。 */
        public void scaleNearPlaneDistance(float factor) {
            fogData.environmentalStart *= factor;
        }
    }

    /** 定制玩家可见雾的<b>颜色</b>时触发。 */
    public static class ComputeFogColor extends ViewportEvent {
        private final Vector4f color;

        public ComputeFogColor(Camera camera, float partialTicks, Vector4f color) {
            super(Minecraft.getInstance().gameRenderer, camera, partialTicks);
            this.color = color;
        }

        /** {@return 雾的红色分量} */
        public float getRed() {
            return this.color.x;
        }

        /** 设置雾的红色分量。 */
        public void setRed(float red) {
            this.color.x = red;
        }

        /** {@return 雾的绿色分量} */
        public float getGreen() {
            return this.color.y;
        }

        /** 设置雾的绿色分量。 */
        public void setGreen(float green) {
            this.color.y = green;
        }

        /** {@return 雾的蓝色分量} */
        public float getBlue() {
            return this.color.z;
        }

        /** 设置雾的蓝色分量。 */
        public void setBlue(float blue) {
            this.color.z = blue;
        }
    }

    /** 允许修改玩家相机角度时触发，例如施加 roll（侧倾）。 */
    public static class ComputeCameraAngles extends ViewportEvent {
        private float yaw;
        private float pitch;
        private float roll;

        public ComputeCameraAngles(Camera camera, float renderPartialTicks, float yaw, float pitch, float roll) {
            super(Minecraft.getInstance().gameRenderer, camera, renderPartialTicks);
            this.setYaw(yaw);
            this.setPitch(pitch);
            this.setRoll(roll);
        }

        /** {@return 相机 yaw} */
        public float getYaw() {
            return yaw;
        }

        /** 设置相机 yaw。 */
        public void setYaw(float yaw) {
            this.yaw = yaw;
        }

        /** {@return 相机 pitch} */
        public float getPitch() {
            return pitch;
        }

        /** 设置相机 pitch。 */
        public void setPitch(float pitch) {
            this.pitch = pitch;
        }

        /** {@return 相机 roll} */
        public float getRoll() {
            return roll;
        }

        /** 设置相机 roll。 */
        public void setRoll(float roll) {
            this.roll = roll;
        }
    }

    /** 修改原始视场角（FOV）时触发：在 FOV 设置应用之后、反胃等修正之前。 */
    public static class ComputeFov extends ViewportEvent {
        private float fov;

        public ComputeFov(GameRenderer renderer, Camera camera, float renderPartialTicks, float fov) {
            super(renderer, camera, renderPartialTicks);
            this.setFOV(fov);
        }

        /** {@return 原始视场角值} */
        public float getFOV() {
            return fov;
        }

        /** 设置视场角值。 */
        public void setFOV(float fov) {
            this.fov = fov;
        }
    }
}
