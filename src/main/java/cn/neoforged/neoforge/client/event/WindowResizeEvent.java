package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import com.mojang.blaze3d.platform.Window;

/**
 * NeoForge 兼容层：Minecraft 窗口尺寸变化时触发（含 GUI 缩放变更、切换全屏、unicode 字体选项变更）。
 */
public class WindowResizeEvent extends Event {
    private final Window window;

    public WindowResizeEvent(Window window) {
        this.window = window;
    }

    /** {@return 窗口} */
    public Window getWindow() {
        return window;
    }
}
