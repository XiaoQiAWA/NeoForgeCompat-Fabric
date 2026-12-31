package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * NeoForge 兼容层：HUD 渲染到屏幕时触发，参见两个子类区分阶段。
 */
public abstract class RenderGuiEvent extends Event {
    private final GuiGraphicsExtractor guiGraphics;

    protected RenderGuiEvent(GuiGraphicsExtractor guiGraphics) {
        this.guiGraphics = guiGraphics;
    }

    public GuiGraphicsExtractor getGuiGraphics() {
        return guiGraphics;
    }

    /**
     * HUD 渲染<b>前</b>触发。可取消：取消后覆盖层不渲染，对应的 {@link Post} 也不会触发。
     */
    public static class Pre extends RenderGuiEvent implements ICancellableEvent {
        public Pre(GuiGraphicsExtractor guiGraphics) {
            super(guiGraphics);
        }
    }

    /** HUD 渲染<b>后</b>触发（对应 {@link Pre} 未被取消时）。 */
    public static class Post extends RenderGuiEvent {
        public Post(GuiGraphicsExtractor guiGraphics) {
            super(guiGraphics);
        }
    }
}
