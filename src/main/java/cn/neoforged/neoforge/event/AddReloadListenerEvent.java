package cn.neoforged.neoforge.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import cn.neoforged.bus.api.Event;

/**
 *  NeoForge 兼容层：数据重载监听器注册事件。
 *
 * <p>NeoForge 26.4 已改用 {@code AddServerReloadListenersEvent}；Zeta 仍监听该事件，因此保留此兼容版本。</p>
 */
public class AddReloadListenerEvent extends Event {
  private final ReloadableServerResources serverResources;
  private final RegistryAccess registryAccess;
  private final List<PreparableReloadListener> listeners = new ArrayList<>();

  public AddReloadListenerEvent(ReloadableServerResources serverResources, RegistryAccess registryAccess) {
    this.serverResources = serverResources;
    this.registryAccess = registryAccess;
  }

  public void addListener(PreparableReloadListener listener) {
    listeners.add(listener);
  }

  public ReloadableServerResources getServerResources() {
    return serverResources;
  }

  public RegistryAccess getRegistryAccess() {
    return registryAccess;
  }

  public List<PreparableReloadListener> getListeners() {
    return Collections.unmodifiableList(listeners);
  }
}
