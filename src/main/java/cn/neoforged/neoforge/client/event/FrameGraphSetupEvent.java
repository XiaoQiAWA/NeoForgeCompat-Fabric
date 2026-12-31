package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.Matrix4fc;

/**
 * NeoForge 兼容层：关卡渲染开始时帧图（frame graph）建立、原版帧通道建立之前触发。
 */
public final class FrameGraphSetupEvent extends Event {
    private final FrameGraphBuilder builder;
    private final LevelTargetBundle targets;
    private final Frustum frustum;
    private final CameraRenderState cameraState;
    private final Matrix4fc modelViewMatrix;
    private final ProfilerFiller profiler;

    public FrameGraphSetupEvent(
            FrameGraphBuilder builder,
            LevelTargetBundle targets,
            CameraRenderState cameraState,
            Matrix4fc modelViewMatrix,
            ProfilerFiller profiler) {
        this.builder = builder;
        this.targets = targets;
        this.frustum = cameraState.cullFrustum;
        this.cameraState = cameraState;
        this.modelViewMatrix = modelViewMatrix;
        this.profiler = profiler;
    }

    /** {@return 用于建立帧图的 FrameGraphBuilder} */
    public FrameGraphBuilder getFrameGrapBuilder() {
        return builder;
    }

    /** {@return 关卡渲染使用的渲染目标束} */
    public LevelTargetBundle getTargetBundle() {
        return targets;
    }

    /** {@return 视锥剔除器} */
    public Frustum getFrustum() {
        return frustum;
    }

    /** {@return 从活动 Camera 提取的 CameraRenderState} */
    public CameraRenderState getCameraState() {
        return cameraState;
    }

    /** {@return 模型视图矩阵} */
    public Matrix4fc getModelViewMatrix() {
        return modelViewMatrix;
    }

    /** {@return 活动的 ProfilerFiller} */
    public ProfilerFiller getProfiler() {
        return profiler;
    }
}
