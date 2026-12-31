package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;

/**
 * NeoForge 兼容层：游戏暂停状态即将或已经改变时触发。
 */
public abstract class ClientPauseChangeEvent extends Event {
    private final boolean pause;

    public ClientPauseChangeEvent(boolean pause) {
        this.pause = pause;
    }

    /** 暂停状态即将改变时触发；取消可阻止状态改变。 */
    public static class Pre extends ClientPauseChangeEvent implements ICancellableEvent {
        public Pre(boolean pause) {
            super(pause);
        }
    }

    /** 暂停状态已经改变后触发。 */
    public static class Post extends ClientPauseChangeEvent {
        public Post(boolean pause) {
            super(pause);
        }
    }

    /**
     * {@return 暂停状态} 在 {@link Pre} 上是即将生效的状态（取消不会改变该值），
     * 在 {@link Post} 上是已生效的状态。
     */
    public boolean isPaused() {
        return pause;
    }
}
