package cn.neoforged.fml.event.lifecycle;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;

/**  NeoForge 兼容层：加载完成事件。 */
public class FMLLoadCompleteEvent extends Event implements IModBusEvent {
  public void enqueueWork(Runnable runnable) {
    runnable.run();
  }
}
