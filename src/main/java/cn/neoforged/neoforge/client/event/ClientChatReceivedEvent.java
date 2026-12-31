package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import java.util.UUID;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：客户端收到聊天消息时触发，可用于过滤或屏蔽消息。
 *
 * <p>可取消：取消后消息不会显示在聊天窗口。</p>
 */
public class ClientChatReceivedEvent extends Event implements ICancellableEvent {
    private Component message;
    private final ChatType.@Nullable Bound boundChatType;
    private final UUID sender;

    public ClientChatReceivedEvent(ChatType.@Nullable Bound boundChatType, Component message, UUID sender) {
        this.boundChatType = boundChatType;
        this.message = message;
        this.sender = sender;
    }

    /** {@return 将显示在聊天窗口的消息（事件未取消时）} */
    public Component getMessage() {
        return message;
    }

    /** 设置将显示的新消息。 */
    public void setMessage(Component message) {
        this.message = message;
    }

    /**
     * {@return 消息的绑定聊天类型，包含聊天类型、发送者显示名与可空的目标名}
     *
     * <p>消息没有特定来源（如系统消息）时可能为 {@code null}。</p>
     */
    public ChatType.@Nullable Bound getBoundChatType() {
        return this.boundChatType;
    }

    /** {@return 消息发送者；系统消息为 {@link Util#NIL_UUID}} */
    public UUID getSender() {
        return this.sender;
    }

    /** {@return 消息是否由系统发送} */
    public boolean isSystem() {
        return this.sender.equals(Util.NIL_UUID);
    }

    /** 玩家聊天消息接收事件。 */
    public static class Player extends ClientChatReceivedEvent {
        private final PlayerChatMessage playerChatMessage;

        public Player(ChatType.Bound boundChatType, Component message, PlayerChatMessage playerChatMessage, UUID sender) {
            super(boundChatType, message, sender);
            this.playerChatMessage = playerChatMessage;
        }

        /** {@return 完整的玩家聊天消息，含发送者 UUID、签名数据与可选的未签名内容} */
        public PlayerChatMessage getPlayerChatMessage() {
            return this.playerChatMessage;
        }
    }

    /** 系统聊天消息接收事件。 */
    public static class System extends ClientChatReceivedEvent {
        private final boolean overlay;

        public System(Component message, boolean overlay) {
            super(null, message, Util.NIL_UUID);
            this.overlay = overlay;
        }

        /** {@return 消息是否显示在叠加层} */
        public boolean isOverlay() {
            return this.overlay;
        }
    }
}
