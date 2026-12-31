package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import com.google.common.base.Strings;

/**
 * NeoForge 兼容层：客户端即将向服务器发送聊天消息时触发。
 *
 * <p>可取消：取消后消息不会发送到服务器。</p>
 */
public class ClientChatEvent extends Event implements ICancellableEvent {
    private String message;
    private final String originalMessage;

    public ClientChatEvent(String message) {
        this.setMessage(message);
        this.originalMessage = Strings.nullToEmpty(message);
        this.message = this.originalMessage;
    }

    /** {@return 将发送到服务器的消息（事件未取消时），可被修改} */
    public String getMessage() {
        return this.message;
    }

    /** 设置将要发送的新消息。 */
    public void setMessage(String message) {
        this.message = Strings.nullToEmpty(message);
    }

    /** {@return 最初要发送的消息，不可被修改} */
    public String getOriginalMessage() {
        return this.originalMessage;
    }
}
