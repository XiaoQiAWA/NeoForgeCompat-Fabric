package cn.neoforged.neoforge.compat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import cn.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import cn.neoforged.neoforge.client.gui.GuiLayer;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/** HUD 图层事件的共享触发工具，供多个客户端 Mixin 复用。 */
public final class HudLayerCompat {
  private static final MethodHandle EXTRACT_ARMOR = neocompat$findExtractArmor();

  private HudLayerCompat() {
  }

  private static MethodHandle neocompat$findExtractArmor() {
    try {
      MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(Hud.class, MethodHandles.lookup());
      return lookup.findStatic(Hud.class, "extractArmor", MethodType.methodType(void.class,
          GuiGraphicsExtractor.class, Player.class, int.class, int.class, int.class, int.class));
    } catch (ReflectiveOperationException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  /** 构造护甲图层的真实回调（原版 extractArmor 是私有静态方法）。 */
  public static GuiLayer armorLayer(Player player, int yLineBase, int numHealthRows, int healthRowHeight, int xLeft) {
    return graphics -> {
      try {
        EXTRACT_ARMOR.invokeExact(graphics, player, yLineBase, numHealthRows, healthRowHeight, xLeft);
      } catch (Throwable t) {
        throw new RuntimeException(t);
      }
    };
  }

  /** 触发图层绘制前事件，返回是否应跳过该图层。 */
  public static boolean firePre(GuiGraphicsExtractor graphics, Identifier name, GuiLayer layer) {
    RenderGuiLayerEvent.Pre event = new RenderGuiLayerEvent.Pre(graphics, name, layer);
    NeoForgeRegistrationBridge.post(event);
    return event.isCanceled();
  }

  /** 触发图层绘制后事件。 */
  public static void firePost(GuiGraphicsExtractor graphics, Identifier name, GuiLayer layer) {
    NeoForgeRegistrationBridge.post(new RenderGuiLayerEvent.Post(graphics, name, layer));
  }
}
