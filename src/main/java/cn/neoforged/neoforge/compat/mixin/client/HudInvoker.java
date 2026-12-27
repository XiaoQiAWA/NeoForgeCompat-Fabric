package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** (Freecode) 暴露 Hud 的私有绘制方法，供 RenderGuiLayerEvent 的 GuiLayer 回调使用。 */
@Mixin(Hud.class)
public interface HudInvoker {
  @Invoker("extractCameraOverlays")
  void neocompat$extractCameraOverlays(GuiGraphicsExtractor graphics);

  @Invoker("extractCrosshair")
  void neocompat$extractCrosshair(GuiGraphicsExtractor graphics);

  @Invoker("extractEffects")
  void neocompat$extractEffects(GuiGraphicsExtractor graphics);

  @Invoker("extractBossOverlay")
  void neocompat$extractBossOverlay(GuiGraphicsExtractor graphics);

  @Invoker("extractItemHotbar")
  void neocompat$extractItemHotbar(GuiGraphicsExtractor graphics);

  @Invoker("extractSelectedItemName")
  void neocompat$extractSelectedItemName(GuiGraphicsExtractor graphics);

  @Invoker("extractVehicleHealth")
  void neocompat$extractVehicleHealth(GuiGraphicsExtractor graphics);

  @Invoker("extractPlayerHealth")
  void neocompat$extractPlayerHealth(GuiGraphicsExtractor graphics);

  @Invoker("extractFood")
  void neocompat$extractFood(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight);

  @Invoker("extractAirBubbles")
  void neocompat$extractAirBubbles(GuiGraphicsExtractor graphics, Player player, int vehicleHearts, int yLineAir, int xRight);

  @Invoker("extractOverlayMessage")
  void neocompat$extractOverlayMessage(GuiGraphicsExtractor graphics);

  @Invoker("extractTitle")
  void neocompat$extractTitle(GuiGraphicsExtractor graphics);

  @Invoker("extractChat")
  void neocompat$extractChat(GuiGraphicsExtractor graphics);

  @Invoker("extractScoreboardSidebar")
  void neocompat$extractScoreboardSidebar(GuiGraphicsExtractor graphics);

  @Invoker("extractSleepOverlay")
  void neocompat$extractSleepOverlay(GuiGraphicsExtractor graphics);

  @Invoker("extractDemoOverlay")
  void neocompat$extractDemoOverlay(GuiGraphicsExtractor graphics);

  @Invoker("extractSubtitleOverlay")
  void neocompat$extractSubtitleOverlay(GuiGraphicsExtractor graphics, boolean deferRendering);
}
