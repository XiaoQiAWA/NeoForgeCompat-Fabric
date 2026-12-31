package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：实体渲染器渲染名牌前后触发的两个子事件。
 *
 * <p>仅逻辑客户端触发。</p>
 */
public abstract class RenderNameTagEvent extends Event {
    private final EntityRenderState renderState;
    private final EntityRenderer<?, ?> entityRenderer;
    private final float partialTick;

    public RenderNameTagEvent(EntityRenderState renderState, EntityRenderer<?, ?> entityRenderer, float partialTick) {
        this.renderState = renderState;
        this.entityRenderer = entityRenderer;
        this.partialTick = partialTick;
    }

    /** {@return 名牌所属实体的渲染状态} */
    public EntityRenderState getEntityRenderState() {
        return renderState;
    }

    /** {@return 渲染名牌的实体渲染器} */
    public EntityRenderer<?, ?> getEntityRenderer() {
        return this.entityRenderer;
    }

    /** {@return 部分刻} */
    public float getPartialTick() {
        return this.partialTick;
    }

    /**
     * 实体渲染器提取与名牌相关的渲染状态时触发，可控制名牌是否渲染以及修改名牌文本。
     */
    public static class CanRender extends RenderNameTagEvent {
        private final Entity entity;
        @Nullable
        private final Component originalContent;
        @Nullable
        private Component content;
        private TriState canRender = TriState.DEFAULT;

        public CanRender(Entity entity, EntityRenderState renderState, @Nullable Component content, EntityRenderer<?, ?> entityRenderer, float partialTick) {
            super(renderState, entityRenderer, partialTick);
            this.entity = entity;
            this.originalContent = content;
            this.content = content;
        }

        /** {@return 名牌所属的实体} */
        public Entity getEntity() {
            return entity;
        }

        /** {@return 名牌上的原始文本} */
        @Nullable
        public Component getOriginalContent() {
            return this.originalContent;
        }

        /**
         * 设置名牌是否渲染：{@link TriState#TRUE} / {@link TriState#FALSE} 分别允许/禁止渲染；
         * {@link TriState#DEFAULT} 时按 {@code EntityRenderer#shouldShowName} 的结果决定。
         */
        public void setCanRender(TriState canRender) {
            this.canRender = canRender;
        }

        /** {@return 名牌是否将渲染} */
        public TriState canRender() {
            return canRender;
        }

        /** 设置名牌的新文本。 */
        public void setContent(Component contents) {
            this.content = contents;
        }

        /** {@return 将渲染的名牌文本} */
        @Nullable
        public Component getContent() {
            return this.content;
        }
    }

    /**
     * 实体渲染器渲染名牌前触发，可做出反应、执行自定义渲染或取消原版渲染。
     */
    public static class DoRender extends RenderNameTagEvent implements ICancellableEvent {
        private final Component content;
        private final PoseStack poseStack;
        private final SubmitNodeCollector submitNodeCollector;
        private final CameraRenderState cameraRenderState;

        public DoRender(EntityRenderState renderState, Component content, EntityRenderer<?, ?> entityRenderer, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, float partialTick) {
            super(renderState, entityRenderer, partialTick);
            this.content = content;
            this.poseStack = poseStack;
            this.submitNodeCollector = submitNodeCollector;
            this.cameraRenderState = cameraRenderState;
        }

        /** {@return 名牌文本} */
        public Component getContent() {
            return this.content;
        }

        /** {@return 渲染使用的 pose stack} */
        public PoseStack getPoseStack() {
            return this.poseStack;
        }

        /** {@return 渲染缓冲的来源} */
        public SubmitNodeCollector getSubmitNodeCollector() {
            return this.submitNodeCollector;
        }

        /** {@return 观察名牌的相机渲染状态} */
        public CameraRenderState getCameraRenderState() {
            return cameraRenderState;
        }
    }
}
