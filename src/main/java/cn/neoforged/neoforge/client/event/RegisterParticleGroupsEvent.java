package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;

/**
 * NeoForge 兼容层：注册额外粒子组工厂的事件，供 {@link ParticleEngine} 创建粒子组时使用。
 *
 * <p>在模组事件总线上、仅逻辑客户端触发。</p>
 */
public class RegisterParticleGroupsEvent extends Event implements IModBusEvent {
    private final Map<ParticleRenderType, Function<ParticleEngine, ParticleGroup<?>>> particleGroupFactories;
    private final List<ParticleRenderType> particleRenderOrder;

    public RegisterParticleGroupsEvent(
            Map<ParticleRenderType, Function<ParticleEngine, ParticleGroup<?>>> particleGroupFactories,
            List<ParticleRenderType> particleRenderOrder) {
        this.particleGroupFactories = particleGroupFactories;
        this.particleRenderOrder = particleRenderOrder;
    }

    /**
     * 为给定粒子渲染类型注册粒子组工厂。
     *
     * @throws IllegalArgumentException 该渲染类型已注册过工厂时抛出
     */
    public void register(ParticleRenderType group, Function<ParticleEngine, ParticleGroup<?>> factory) {
        if (particleGroupFactories.putIfAbsent(group, factory) != null) {
            throw new IllegalArgumentException("Factory already registered for provided particle render type: " + group.name());
        }

        particleRenderOrder.add(group);
    }
}
