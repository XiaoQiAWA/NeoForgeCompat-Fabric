package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.neoforge.client.IRenderableSection;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/**
 * NeoForge 兼容层：在方块实体渲染器、实体渲染器与粒子之外提交自定义几何体。
 *
 * <p>提交使用的自定义渲染状态须在 {@code ExtractLevelRenderStateEvent} 中提取并存入
 * {@link LevelRenderState}。事件在粒子提交与不透明提交渲染之间触发。</p>
 */
public final class SubmitCustomGeometryEvent extends Event {
    private final LevelRenderState levelRenderState;
    private final SubmitNodeCollector submitNodeCollector;
    private final PoseStack poseStack;
    private final Iterable<? extends IRenderableSection> renderableSections;

    public SubmitCustomGeometryEvent(LevelRenderState levelRenderState, SubmitNodeCollector submitNodeCollector, PoseStack poseStack, Iterable<? extends IRenderableSection> renderableSections) {
        this.levelRenderState = levelRenderState;
        this.submitNodeCollector = submitNodeCollector;
        this.poseStack = poseStack;
        this.renderableSections = renderableSections;
    }

    /** {@return 关卡渲染状态} */
    public LevelRenderState getLevelRenderState() {
        return levelRenderState;
    }

    /** {@return 用于提交几何体的 submit node 收集器} */
    public SubmitNodeCollector getSubmitNodeCollector() {
        return submitNodeCollector;
    }

    /** {@return 提交几何体使用的 pose stack} */
    public PoseStack getPoseStack() {
        return poseStack;
    }

    /**
     * {@return 所有可见 Section 的可迭代对象}
     *
     * <p>推荐使用 {@code Iterable#forEach}，底层渲染器可据此优化可见 Section 的获取方式。</p>
     */
    public Iterable<? extends IRenderableSection> getRenderableSections() {
        return renderableSections;
    }
}
