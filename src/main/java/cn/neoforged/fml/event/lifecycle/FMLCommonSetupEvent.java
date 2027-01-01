package cn.neoforged.fml.event.lifecycle;

import cn.neoforged.bus.api.Event;

/** NeoForge 兼容层：通用初始化事件。 */
public class FMLCommonSetupEvent extends Event {
  // (DeepSeek) 26.4: 原版数据组件在服务器首次 reload 时才绑定（Components not bound yet），
  // enqueueWork 的任务延迟到服务器启动完成（数据绑定后）再执行，与 NeoForge 语义一致
  private static final java.util.List<Runnable> deferredWork = new java.util.concurrent.CopyOnWriteArrayList<>();
  private static boolean workDispatched;

  public static void addCommonSetupWork(Runnable runnable) {
    if (workDispatched) {
      runnable.run();
    } else {
      deferredWork.add(runnable);
    }
  }

  /** 服务器启动完成、数据组件已绑定后调用，执行排队的初始化任务。 */
  public static void dispatchDeferredWork() {
    workDispatched = true;
    for (Runnable runnable : deferredWork) {
      try {
        runnable.run();
      } catch (Throwable throwable) {
        org.apache.logging.log4j.LogManager.getLogger("NeoForgeCompat/CommonSetup")
            .error("Failed to run deferred common setup work", throwable);
      }
    }
    deferredWork.clear();
  }

  public void enqueueWork(Runnable runnable) {
    addCommonSetupWork(runnable);
  }
}