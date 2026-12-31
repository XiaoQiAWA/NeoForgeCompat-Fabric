package cn.neoforged.neoforge.client.event;

import cn.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.minecraft.world.entity.player.Player;

/**
 * NeoForge 兼容层：由原版 {@code Hud.HeartType#forPlayer} 触发，允许模组更改血条显示的心形图标。
 *
 * <p>仅客户端触发。</p>
 *
 * <p>适配说明：原版 26.4 中 {@code Hud.HeartType} 是 {@code Hud} 的私有嵌套枚举，
 * 兼容层无法直接引用，此处以 {@link Object} 承载（运行时即 {@code Hud.HeartType} 枚举实例）。</p>
 */
public class PlayerHeartTypeEvent extends PlayerEvent {
    private final Object originalType;
    private Object type;

    public PlayerHeartTypeEvent(Player player, Object type) {
        super(player);
        this.type = type;
        this.originalType = type;
    }

    /** {@return 原版本会显示的原始心形类型} */
    public Object getOriginalType() {
        return originalType;
    }

    /** {@return 将显示在血条上的心形类型} */
    public Object getType() {
        return type;
    }

    /** 设置将显示在玩家血条上的心形类型。 */
    public void setType(Object type) {
        this.type = type;
    }
}
