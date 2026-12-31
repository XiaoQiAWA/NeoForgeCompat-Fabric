package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/**
 * NeoForge 兼容层：在主帧通道准备半透明渲染、为 {@link RenderLevelStageEvent} 准备 GPU 缓冲时触发。
 *
 * <p>在该渲染阶段使用 {@code RenderSystem.AutoStorageIndexBuffer} 的渲染器必须通过此事件
 * 调用其 {@code requestIndexCount(int)} 预先申请索引缓冲大小。</p>
 */
public final class PrepareRenderBuffersEvent extends Event {
    private final LevelRenderer levelRenderer;
    private final LevelRenderState levelRenderState;
    private final OptionsRenderState optionsRenderState;

    public PrepareRenderBuffersEvent(LevelRenderer levelRenderer, LevelRenderState levelRenderState, OptionsRenderState optionsRenderState) {
        this.levelRenderer = levelRenderer;
        this.levelRenderState = levelRenderState;
        this.optionsRenderState = optionsRenderState;
    }

    /** {@return 关卡渲染器} */
    public LevelRenderer getLevelRenderer() {
        return levelRenderer;
    }

    /** {@return 关卡渲染状态} */
    public LevelRenderState getLevelRenderState() {
        return levelRenderState;
    }

    /** {@return 选项渲染状态} */
    public OptionsRenderState getOptionsRenderState() {
        return optionsRenderState;
    }
}
