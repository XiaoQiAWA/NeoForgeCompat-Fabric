package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import net.minecraft.client.gui.components.toasts.Toast;

/**
 * NeoForge 兼容层：客户端将 {@link Toast} 消息加入显示队列时触发。
 * Toast 是屏幕右上方的小弹窗（如解锁成就/配方提示）。
 *
 * <p>可取消：取消后 toast 不会入队，也永远不会渲染。</p>
 */
public class ToastAddEvent extends Event implements ICancellableEvent {
    private final Toast toast;

    public ToastAddEvent(Toast toast) {
        this.toast = toast;
    }

    public Toast getToast() {
        return toast;
    }
}
