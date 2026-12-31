package cn.neoforged.neoforge.client.gui;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：PIP 渲染器池。
 *
 * <p>NeoForge 原版通过 {@code canBeReusedFor} 复用渲染器；
 * 原版 26.4 无此方法，兼容层每帧新建渲染器（行为等价于永不复用）。</p>
 */
@ApiStatus.Internal
public class PictureInPictureRendererPool<T extends PictureInPictureRenderState> implements AutoCloseable {
    private final PictureInPictureRendererRegistration<T> factory;
    private Object2ObjectMap<T, PictureInPictureRenderer<T>> renderersLastFrame = new Object2ObjectOpenHashMap<>();
    private Object2ObjectMap<T, PictureInPictureRenderer<T>> renderersThisFrame = new Object2ObjectOpenHashMap<>();

    public PictureInPictureRendererPool(PictureInPictureRendererRegistration<T> factory) {
        this.factory = factory;
    }

    @Nullable
    public PictureInPictureRenderer<T> get(T state, int guiScale, boolean firstPass) {
        // 兼容层：不复用渲染器，直接新建
        return factory.factory().get();
    }

    /** 帧切换：把本帧渲染器放入下帧候选。 */
    public void onEndFrame() {
        var old = renderersLastFrame;
        renderersLastFrame = renderersThisFrame;
        renderersThisFrame = old;
        renderersThisFrame.clear();
    }

    @Override
    public void close() {
        renderersLastFrame.values().forEach(PictureInPictureRenderer::close);
        renderersThisFrame.values().forEach(PictureInPictureRenderer::close);
        renderersLastFrame.clear();
        renderersThisFrame.clear();
    }
}
