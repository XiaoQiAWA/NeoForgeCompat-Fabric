package cn.neoforged.neoforge.client.registries;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.LogicalSide;
import cn.neoforged.fml.event.IModBusEvent;
import cn.neoforged.neoforge.registries.RegistryBuilder;

/// Fired when new client registries can be constructed and registered.
///
/// This event is fired to register builtin client registries, like the registries in [BuiltInClientRegistries].
/// Builtin registries are registries which can only load entries registered in code.
///
/// This event is fired on the mod-specific event bus, only on the [logical client][LogicalSide#CLIENT].
///
/// @see ModifyClientRegistriesEvent
public final class NewClientRegistryEvent extends Event implements IModBusEvent {
    final List<Registry<?>> registries = new ArrayList<>();

    NewClientRegistryEvent() {}

    /// Creates a registry using the `builder` and registers it.
    ///
    /// @param builder the builder to turn into a [Registry]
    /// @return the built [Registry]
    public <T> Registry<T> create(RegistryBuilder<T> builder) {
        final Registry<T> registry = builder.create();
        register(registry);
        return registry;
    }

    /// Registers an already-created registry.
    /// This allows storing registries in static final fields and registering them later.
    ///
    /// @param registry the registry to register
    public <T> void register(Registry<T> registry) {
        // 兼容层：原版 26.4 的 Registry 无 doesSync；客户端注册表不自动同步
        this.registries.add(registry);
    }
}
