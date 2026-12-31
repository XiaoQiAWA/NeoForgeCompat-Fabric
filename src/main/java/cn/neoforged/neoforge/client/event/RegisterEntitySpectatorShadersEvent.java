package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

/**
 * NeoForge 兼容层：为玩家旁观特定实体注册自定义着色器（原版例子：苦力怕的绿色效果、末影人的反转效果）。
 *
 * <p>在模组事件总线上、仅逻辑客户端触发。</p>
 */
public class RegisterEntitySpectatorShadersEvent extends Event implements IModBusEvent {
    private final Map<EntityType<?>, Identifier> shaders;

    public RegisterEntitySpectatorShadersEvent(Map<EntityType<?>, Identifier> shaders) {
        this.shaders = shaders;
    }

    /** 为给定实体类型注册旁观着色器。 */
    public void register(EntityType<?> entityType, Identifier shader) {
        shaders.put(entityType, shader);
    }
}
