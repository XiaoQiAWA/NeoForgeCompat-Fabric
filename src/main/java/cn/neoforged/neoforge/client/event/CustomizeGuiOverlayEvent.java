package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LerpingBossEvent;

/**
 * NeoForge 兼容层：HUD 覆盖层即将渲染到屏幕时触发，允许修改。
 */
public abstract class CustomizeGuiOverlayEvent extends Event {
    private final Window window;
    private final GuiGraphicsExtractor guiGraphics;

    protected CustomizeGuiOverlayEvent(Window window, GuiGraphicsExtractor guiGraphics) {
        this.window = window;
        this.guiGraphics = guiGraphics;
    }

    public Window getWindow() {
        return window;
    }

    public GuiGraphicsExtractor getGuiGraphics() {
        return guiGraphics;
    }

    /**
     * Boss 血条渲染<b>前</b>触发。可取消：取消后原版血条不渲染，但 Y 增量仍然生效，
     * 以便给替代的自定义元素留出位置。
     */
    public static class BossEventProgress extends CustomizeGuiOverlayEvent implements ICancellableEvent {
        private final LerpingBossEvent bossEvent;
        private final int x;
        private final int y;
        private int increment;

        public BossEventProgress(Window window, GuiGraphicsExtractor guiGraphics, LerpingBossEvent bossEvent, int x, int y, int increment) {
            super(window, guiGraphics);
            this.bossEvent = bossEvent;
            this.x = x;
            this.y = y;
            this.increment = increment;
        }

        /** {@return 当前正在渲染的 Boss 血条} */
        public LerpingBossEvent getBossEvent() {
            return bossEvent;
        }

        /** {@return 血条 X 坐标} */
        public int getX() {
            return x;
        }

        /** {@return 血条 Y 坐标} */
        public int getY() {
            return y;
        }

        /** {@return 渲染下一条血条前应用的 Y 增量，即使事件被取消也生效} */
        public int getIncrement() {
            return increment;
        }

        /** 设置渲染下一条血条前应用的 Y 增量。 */
        public void setIncrement(int increment) {
            this.increment = increment;
        }
    }

    /** 聊天消息覆盖层渲染<b>前</b>触发。 */
    public static class Chat extends CustomizeGuiOverlayEvent {
        private int posX;
        private int posY;

        public Chat(Window window, GuiGraphicsExtractor guiGraphics, int posX, int posY) {
            super(window, guiGraphics);
            this.setPosX(posX);
            this.setPosY(posY);
        }

        /** {@return 聊天覆盖层 X 坐标} */
        public int getPosX() {
            return posX;
        }

        /** 设置聊天覆盖层 X 坐标。 */
        public void setPosX(int posX) {
            this.posX = posX;
        }

        /** {@return 聊天覆盖层 Y 坐标} */
        public int getPosY() {
            return posY;
        }

        /** 设置聊天覆盖层 Y 坐标。 */
        public void setPosY(int posY) {
            this.posY = posY;
        }
    }
}
