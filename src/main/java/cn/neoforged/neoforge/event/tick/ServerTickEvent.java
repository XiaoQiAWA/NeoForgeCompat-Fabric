package cn.neoforged.neoforge.event.tick;

import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import cn.neoforged.bus.api.Event;

/** NeoForge 兼容层：服务器 tick 事件基类。 */
public abstract class ServerTickEvent extends Event {
  private final BooleanSupplier hasTime;
  private final MinecraftServer server;

  protected ServerTickEvent(BooleanSupplier hasTime, MinecraftServer server) {
    this.hasTime = hasTime;
    this.server = server;
  }

  public boolean hasTime() {
    return this.hasTime.getAsBoolean();
  }

  public MinecraftServer getServer() {
    return server;
  }

  public static class Pre extends ServerTickEvent {
    public Pre(BooleanSupplier haveTime, MinecraftServer server) {
      super(haveTime, server);
    }
  }

  public static class Post extends ServerTickEvent {
    public Post(BooleanSupplier haveTime, MinecraftServer server) {
      super(haveTime, server);
    }
  }
}
