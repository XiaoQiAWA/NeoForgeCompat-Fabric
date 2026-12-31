package cn.neoforged.neoforge.registries.callback;

import cn.neoforged.neoforge.registries.IRegistryExtension;

/**
 * Marker interface for registry callbacks.
 * Register to {@link IRegistryExtension#addCallback(RegistryCallback)}.
 */
public sealed interface RegistryCallback<T> permits AddCallback, BakeCallback, ClearCallback {}
