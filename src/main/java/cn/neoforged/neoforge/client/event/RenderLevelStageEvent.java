package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.neoforge.client.IRenderableSection;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.commands.RenderPass;
import java.util.Objects;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：在 {@code LevelRenderer#render} 与 {@code GameRenderer#renderLevel} 的各阶段触发。
 *
 * <p>各阶段使用的自定义渲染状态应在 {@code ExtractLevelRenderStateEvent} 中提取并存入
 * {@link LevelRenderState}。除 {@link AfterSky} 与 {@link AfterLevel} 外的阶段都提供活动的
 * {@link RenderPass}，事件处理器内必须使用它而非自建。带活动 RenderPass 的阶段的缓冲上传与
 * 缓冲扩容（含 {@code RenderSystem.AutoStorageIndexBuffer}）必须在 {@code PrepareRenderBuffersEvent}
 * 中进行。向 SubmitNodeCollector 系统提交自定义几何体请改用 {@code SubmitCustomGeometryEvent}。</p>
 *
 * <p>子事件不可取消，在主事件总线上、仅逻辑客户端触发，顺序如下：
 * AfterSky → AfterOpaqueBlocks → AfterOpaqueFeatures →（开启透明度改进时 OitTranslucent，
 * 否则 AfterTranslucentFeatures → AfterTranslucentBlocks → AfterTranslucentParticles → AfterWeather）→ AfterLevel。</p>
 */
public abstract class RenderLevelStageEvent extends Event {
    private final LevelRenderer levelRenderer;
    private final LevelRenderState levelRenderState;
    private final PoseStack poseStack;
    private final Matrix4fc modelViewMatrix;
    private final Iterable<? extends IRenderableSection> renderableSections;
    @Nullable
    private final RenderPass renderPass;

    public RenderLevelStageEvent(LevelRenderer levelRenderer, LevelRenderState levelRenderState, @Nullable PoseStack poseStack, Matrix4fc modelViewMatrix, Iterable<? extends IRenderableSection> renderableSections, @Nullable RenderPass renderPass) {
        this.levelRenderer = levelRenderer;
        this.levelRenderState = levelRenderState;
        this.poseStack = poseStack != null ? poseStack : new PoseStack();
        this.modelViewMatrix = modelViewMatrix;
        this.renderableSections = renderableSections;
        this.renderPass = renderPass;
    }

    /** {@return 关卡渲染器} */
    public LevelRenderer getLevelRenderer() {
        return levelRenderer;
    }

    /** {@return 关卡渲染状态} */
    public LevelRenderState getLevelRenderState() {
        return levelRenderState;
    }

    /** {@return 渲染使用的 pose stack} */
    public PoseStack getPoseStack() {
        return poseStack;
    }

    /** {@return 渲染使用的模型视图矩阵} */
    public Matrix4fc getModelViewMatrix() {
        return modelViewMatrix;
    }

    /**
     * {@return 所有可见 Section 的可迭代对象}
     *
     * <p>推荐使用 {@code Iterable#forEach}，底层渲染器可据此优化可见 Section 的获取方式。</p>
     */
    public Iterable<? extends IRenderableSection> getRenderableSections() {
        return renderableSections;
    }

    /** {@return 本渲染阶段的活动 RenderPass（若无则抛异常）}；返回的 RenderPass 不可关闭。 */
    protected RenderPass getRenderPass() {
        return Objects.requireNonNull(this.renderPass, "This render stage does not provide an active render pass");
    }

    /** 天空渲染完成后触发，是首个子事件。 */
    public static class AfterSky extends RenderLevelStageEvent {
        public AfterSky(LevelRenderer levelRenderer, LevelRenderState levelRenderState, @Nullable PoseStack poseStack, Matrix4fc modelViewMatrix, Iterable<? extends IRenderableSection> renderableSections) {
            super(levelRenderer, levelRenderState, poseStack, modelViewMatrix, renderableSections, null);
        }
    }

    /** 不透明与镂空区块几何体渲染后、实体渲染早期触发。 */
    public static class AfterOpaqueBlocks extends RenderLevelStageEvent {
        public AfterOpaqueBlocks(LevelRenderer levelRenderer, LevelRenderState levelRenderState, @Nullable PoseStack poseStack, Matrix4fc modelViewMatrix, Iterable<? extends IRenderableSection> renderableSections, RenderPass renderPass) {
            super(levelRenderer, levelRenderState, poseStack, modelViewMatrix, renderableSections, renderPass);
        }

        @Override
        public RenderPass getRenderPass() {
            return super.getRenderPass();
        }
    }

    /** 实体、方块实体与粒子等不透明“特性”渲染后触发。 */
    public static class AfterOpaqueFeatures extends RenderLevelStageEvent {
        public AfterOpaqueFeatures(LevelRenderer levelRenderer, LevelRenderState levelRenderState, @Nullable PoseStack poseStack, Matrix4fc modelViewMatrix, Iterable<? extends IRenderableSection> renderableSections, RenderPass renderPass) {
            super(levelRenderer, levelRenderState, poseStack, modelViewMatrix, renderableSections, renderPass);
        }

        @Override
        public RenderPass getRenderPass() {
            return super.getRenderPass();
        }
    }

    /** 经典半透明通道中，实体与方块实体等半透明“特性”渲染后触发。 */
    public static class AfterTranslucentFeatures extends RenderLevelStageEvent {
        public AfterTranslucentFeatures(LevelRenderer levelRenderer, LevelRenderState levelRenderState, @Nullable PoseStack poseStack, Matrix4fc modelViewMatrix, Iterable<? extends IRenderableSection> renderableSections, RenderPass renderPass) {
            super(levelRenderer, levelRenderState, poseStack, modelViewMatrix, renderableSections, renderPass);
        }

        @Override
        public RenderPass getRenderPass() {
            return super.getRenderPass();
        }
    }

    /** 经典半透明通道中，半透明区块几何体渲染后触发。 */
    public static class AfterTranslucentBlocks extends RenderLevelStageEvent {
        public AfterTranslucentBlocks(LevelRenderer levelRenderer, LevelRenderState levelRenderState, @Nullable PoseStack poseStack, Matrix4fc modelViewMatrix, Iterable<? extends IRenderableSection> renderableSections, RenderPass renderPass) {
            super(levelRenderer, levelRenderState, poseStack, modelViewMatrix, renderableSections, renderPass);
        }

        @Override
        public RenderPass getRenderPass() {
            return super.getRenderPass();
        }
    }

    /** 经典半透明通道中，粒子等半透明“特性”渲染后触发。 */
    public static class AfterTranslucentParticles extends RenderLevelStageEvent {
        public AfterTranslucentParticles(LevelRenderer levelRenderer, LevelRenderState levelRenderState, @Nullable PoseStack poseStack, Matrix4fc modelViewMatrix, Iterable<? extends IRenderableSection> renderableSections, RenderPass renderPass) {
            super(levelRenderer, levelRenderState, poseStack, modelViewMatrix, renderableSections, renderPass);
        }

        @Override
        public RenderPass getRenderPass() {
            return super.getRenderPass();
        }
    }

    /** 经典半透明通道中，天气渲染后、世界边界渲染前触发。 */
    public static class AfterWeather extends RenderLevelStageEvent {
        public AfterWeather(LevelRenderer levelRenderer, LevelRenderState levelRenderState, @Nullable PoseStack poseStack, Matrix4fc modelViewMatrix, Iterable<? extends IRenderableSection> renderableSections, RenderPass renderPass) {
            super(levelRenderer, levelRenderState, poseStack, modelViewMatrix, renderableSections, renderPass);
        }

        @Override
        public RenderPass getRenderPass() {
            return super.getRenderPass();
        }
    }

    /** OIT 通道中每个 OIT 阶段（半透明区块、特性、世界边界与天气渲染后）触发。 */
    public static class OitTranslucent extends RenderLevelStageEvent {
        private final OitStage oitStage;

        public OitTranslucent(LevelRenderer levelRenderer, LevelRenderState levelRenderState, OitStage oitStage, @Nullable PoseStack poseStack, Matrix4fc modelViewMatrix, Iterable<? extends IRenderableSection> renderableSections, RenderPass renderPass) {
            super(levelRenderer, levelRenderState, poseStack, modelViewMatrix, renderableSections, renderPass);
            this.oitStage = oitStage;
        }

        /** {@return 当前 OIT 阶段} */
        public OitStage getOitStage() {
            return oitStage;
        }

        @Override
        public RenderPass getRenderPass() {
            return super.getRenderPass();
        }
    }

    /** {@code GameRenderer#renderLevel} 中 {@code LevelRenderer#render} 调用之后触发，是最后一个子事件。 */
    public static class AfterLevel extends RenderLevelStageEvent {
        public AfterLevel(LevelRenderer levelRenderer, LevelRenderState levelRenderState, @Nullable PoseStack poseStack, Matrix4fc modelViewMatrix, Iterable<? extends IRenderableSection> renderableSections) {
            super(levelRenderer, levelRenderState, poseStack, modelViewMatrix, renderableSections, null);
        }
    }
}
