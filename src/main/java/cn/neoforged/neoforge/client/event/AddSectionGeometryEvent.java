package cn.neoforged.neoforge.client.event;

import com.google.common.base.Preconditions;
import com.mojang.blaze3d.vertex.SectionBufferBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import cn.neoforged.bus.api.Event;

/**
 * NeoForge 兼容层：向区块 Section 追加静态几何体的事件。
 *
 * <p>事件在主客户端线程、Section 进入（重）构建队列时触发；通过 {@link #addRenderer} 注册的回调
 * 会在执行重建的线程（通常不是主线程）运行，因此非线程安全数据应在事件处理器内取出。</p>
 */
public class AddSectionGeometryEvent extends Event {
    private final List<AdditionalSectionRenderer> additionalRenderers = new ArrayList<>();
    private final BlockPos sectionOrigin;
    private final Level level;

    public AddSectionGeometryEvent(BlockPos sectionOrigin, Level level) {
        this.sectionOrigin = sectionOrigin;
        this.level = level;
    }

    /** 添加一个向 Section 追加几何体的渲染回调。 */
    public void addRenderer(AdditionalSectionRenderer renderer) {
        additionalRenderers.add(renderer);
    }

    /** {@return 所有已添加的渲染器列表，请勿修改} */
    public List<AdditionalSectionRenderer> getAdditionalRenderers() {
        return additionalRenderers;
    }

    /** {@return Section 的原点坐标（Section 内最小坐标的方块）} */
    public BlockPos getSectionOrigin() {
        return sectionOrigin;
    }

    /** {@return 渲染所在的 Level，可能与当前客户端 Level 不同（例如向导书）} */
    public Level getLevel() {
        Preconditions.checkState(Minecraft.getInstance().isSameThread());
        return level;
    }

    /** 在区块网格化过程中被调用的渲染回调。 */
    @FunctionalInterface
    public interface AdditionalSectionRenderer {
        void render(SectionRenderingContext context);
    }

    /** Section 渲染上下文。 */
    public static final class SectionRenderingContext {
        private final Function<ChunkSectionLayer, SectionBufferBuilder> getOrCreateLayer;
        private final BlockAndTintGetter region;
        private final ModelBlockRenderer blockRenderer;

        public SectionRenderingContext(Function<ChunkSectionLayer, SectionBufferBuilder> getOrCreateLayer,
                BlockAndTintGetter region, ModelBlockRenderer blockRenderer) {
            this.getOrCreateLayer = getOrCreateLayer;
            this.region = region;
            this.blockRenderer = blockRenderer;
        }

        /** {@return 给定层对应的缓冲构建器；若 Section 中尚无该层则标记其存在} */
        public SectionBufferBuilder getOrCreateChunkBuffer(ChunkSectionLayer layer) {
            return getOrCreateLayer.apply(layer);
        }

        public ModelBlockRenderer getBlockRenderer() {
            return blockRenderer;
        }

        /** {@return 当前区块网格化线程使用的客户端世界视图，通常仅覆盖 Section 周围一小圈方块} */
        public BlockAndTintGetter getRegion() {
            return region;
        }
    }
}
