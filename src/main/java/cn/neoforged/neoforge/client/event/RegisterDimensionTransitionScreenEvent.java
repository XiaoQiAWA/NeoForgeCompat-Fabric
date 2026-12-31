package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;
import cn.neoforged.neoforge.client.DimensionTransitionScreenManager;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * NeoForge 兼容层：注册维度切换界面效果的事件。
 *
 * <p>优先级：条件效果（指定起点→终点）高于普通的进入/离开效果；
 * 进入效果的优先级高于离开效果。</p>
 *
 * <p>在模组事件总线上、仅逻辑客户端触发。</p>
 */
public class RegisterDimensionTransitionScreenEvent extends Event implements IModBusEvent {
    private final Map<Pair<ResourceKey<Level>, ResourceKey<Level>>, DimensionTransitionScreenManager.ReceivingLevelScreenFactory> conditionalDimensionEffects;
    private final Map<ResourceKey<Level>, DimensionTransitionScreenManager.ReceivingLevelScreenFactory> toEffects;
    private final Map<ResourceKey<Level>, DimensionTransitionScreenManager.ReceivingLevelScreenFactory> fromEffects;

    public RegisterDimensionTransitionScreenEvent(Map<Pair<ResourceKey<Level>, ResourceKey<Level>>, DimensionTransitionScreenManager.ReceivingLevelScreenFactory> conditionalDimensionEffects,
            Map<ResourceKey<Level>, DimensionTransitionScreenManager.ReceivingLevelScreenFactory> toEffects,
            Map<ResourceKey<Level>, DimensionTransitionScreenManager.ReceivingLevelScreenFactory> fromEffects) {
        this.conditionalDimensionEffects = conditionalDimensionEffects;
        this.toEffects = toEffects;
        this.fromEffects = fromEffects;
    }

    /** 注册“进入某维度”时的过渡界面。 */
    public boolean registerIncomingEffect(ResourceKey<Level> dimension, DimensionTransitionScreenManager.ReceivingLevelScreenFactory screen) {
        return this.toEffects.putIfAbsent(dimension, screen) == null;
    }

    /** 注册“离开某维度”时的过渡界面。 */
    public boolean registerOutgoingEffect(ResourceKey<Level> dimension, DimensionTransitionScreenManager.ReceivingLevelScreenFactory screen) {
        return this.fromEffects.putIfAbsent(dimension, screen) == null;
    }

    /** 注册“从某维度进入某维度”的条件过渡界面，优先于普通的进入/离开检查。 */
    public boolean registerConditionalEffect(ResourceKey<Level> toDimension, ResourceKey<Level> fromDimension, DimensionTransitionScreenManager.ReceivingLevelScreenFactory screen) {
        return this.conditionalDimensionEffects.putIfAbsent(Pair.of(toDimension, fromDimension), screen) == null;
    }
}