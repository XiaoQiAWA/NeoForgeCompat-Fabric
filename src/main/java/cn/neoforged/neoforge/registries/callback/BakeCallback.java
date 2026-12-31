package cn.neoforged.neoforge.registries.callback;

import net.minecraft.core.Registry;

/** NeoForge 兼容层：注册表烘焙回调。 */
@FunctionalInterface
public non-sealed interface BakeCallback<T> extends RegistryCallback<T> {
  void onBake(Registry<T> registry);
}
