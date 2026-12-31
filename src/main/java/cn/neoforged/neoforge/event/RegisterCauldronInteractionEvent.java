package cn.neoforged.neoforge.event;

import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

import java.util.HashMap;
import java.util.Map;

/**
 * NeoForge 兼容层：注册坩埚交互的事件。
 *
 * <p>NeoForge 原版用 LateBoundIdMapper 延迟绑定 id；原版 26.4 无 getValue，
 * 兼容层改用普通 Map 承载同样的注册语义。</p>
 */
public abstract sealed class RegisterCauldronInteractionEvent extends Event implements IModBusEvent {
    protected final Map<String, CauldronInteraction.Dispatcher> idMapper;

    protected RegisterCauldronInteractionEvent(Map<String, CauldronInteraction.Dispatcher> idMapper) {
        this.idMapper = idMapper;
    }

    /// 在模组总线上触发，允许模组注册自己的坩埚交互分发器。
    public static final class Dispatcher extends RegisterCauldronInteractionEvent {
        @ApiStatus.Internal
        public Dispatcher(Map<String, CauldronInteraction.Dispatcher> idMapper) {
            super(idMapper);
        }

        public void register(Identifier id, CauldronInteraction.Dispatcher dispatcher) {
            idMapper.put(id.toString(), dispatcher);
        }
    }

    /// 在模组总线上触发，允许模组向现有分发器注册坩埚交互。
    public static final class Interaction extends RegisterCauldronInteractionEvent {
        @ApiStatus.Internal
        public Interaction(Map<String, CauldronInteraction.Dispatcher> idMapper) {
            super(idMapper);
        }

        /// 为指定分发器中的物品注册坩埚交互。
        public void register(Identifier dispatcherId, Item item, CauldronInteraction interaction) {
            CauldronInteraction.Dispatcher dispatcher = idMapper.get(dispatcherId.toString());
            if (dispatcher == null) {
                throw new IllegalArgumentException("No dispatcher registered with id: " + dispatcherId);
            }
            dispatcher.put(item, interaction);
        }

        /// 为指定分发器中的物品标签注册坩埚交互。
        public void register(Identifier dispatcherId, TagKey<Item> itemTag, CauldronInteraction interaction) {
            CauldronInteraction.Dispatcher dispatcher = idMapper.get(dispatcherId.toString());
            if (dispatcher == null) {
                throw new IllegalArgumentException("No dispatcher registered with id: " + dispatcherId);
            }
            dispatcher.put(itemTag, interaction);
        }

        /// 在所有分发器中为物品注册坩埚交互。
        public void registerToAll(Item item, CauldronInteraction interaction) {
            for (CauldronInteraction.Dispatcher dispatcher : idMapper.values()) {
                dispatcher.put(item, interaction);
            }
        }

        /// 在所有分发器中为物品标签注册坩埚交互。
        public void registerToAll(TagKey<Item> itemTag, CauldronInteraction interaction) {
            for (CauldronInteraction.Dispatcher dispatcher : idMapper.values()) {
                dispatcher.put(itemTag, interaction);
            }
        }
    }
}
