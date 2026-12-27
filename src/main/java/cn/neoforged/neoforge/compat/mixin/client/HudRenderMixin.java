package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.world.entity.player.Player;
import cn.neoforged.neoforge.client.gui.GuiLayer;
import cn.neoforged.neoforge.client.gui.VanillaGuiLayers;
import cn.neoforged.neoforge.compat.HudLayerCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * (Freecode) 把 NeoForge 的 {@code RenderGuiLayerEvent} 桥接到原版 HUD 的各个绘制方法。
 *
 * <p>原版 HUD 没有命名图层，这里按方法对应到 {@link VanillaGuiLayers} 的标识符：
 * 绘制前触发 {@code Pre}（可取消以跳过该层），绘制后触发 {@code Post}。</p>
 */
@Mixin(Hud.class)
public abstract class HudRenderMixin {
  private HudInvoker neocompat$invoker() {
    return (HudInvoker) (Object) this;
  }

  @Inject(method = "extractCameraOverlays", at = @At("HEAD"), cancellable = true)
  private void neocompat$cameraOverlaysPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.CAMERA_OVERLAYS, neocompat$invoker()::neocompat$extractCameraOverlays)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractCameraOverlays", at = @At("TAIL"))
  private void neocompat$cameraOverlaysPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.CAMERA_OVERLAYS, neocompat$invoker()::neocompat$extractCameraOverlays);
  }

  @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
  private void neocompat$crosshairPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.CROSSHAIR, neocompat$invoker()::neocompat$extractCrosshair)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractCrosshair", at = @At("TAIL"))
  private void neocompat$crosshairPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.CROSSHAIR, neocompat$invoker()::neocompat$extractCrosshair);
  }

  @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
  private void neocompat$effectsPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.EFFECTS, neocompat$invoker()::neocompat$extractEffects)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractEffects", at = @At("TAIL"))
  private void neocompat$effectsPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.EFFECTS, neocompat$invoker()::neocompat$extractEffects);
  }

  @Inject(method = "extractBossOverlay", at = @At("HEAD"), cancellable = true)
  private void neocompat$bossOverlayPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.BOSS_OVERLAY, neocompat$invoker()::neocompat$extractBossOverlay)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractBossOverlay", at = @At("TAIL"))
  private void neocompat$bossOverlayPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.BOSS_OVERLAY, neocompat$invoker()::neocompat$extractBossOverlay);
  }

  @Inject(method = "extractItemHotbar", at = @At("HEAD"), cancellable = true)
  private void neocompat$hotbarPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.HOTBAR, neocompat$invoker()::neocompat$extractItemHotbar)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractItemHotbar", at = @At("TAIL"))
  private void neocompat$hotbarPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.HOTBAR, neocompat$invoker()::neocompat$extractItemHotbar);
  }

  @Inject(method = "extractSelectedItemName", at = @At("HEAD"), cancellable = true)
  private void neocompat$selectedItemNamePre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.SELECTED_ITEM_NAME, neocompat$invoker()::neocompat$extractSelectedItemName)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractSelectedItemName", at = @At("TAIL"))
  private void neocompat$selectedItemNamePost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.SELECTED_ITEM_NAME, neocompat$invoker()::neocompat$extractSelectedItemName);
  }

  @Inject(method = "extractVehicleHealth", at = @At("HEAD"), cancellable = true)
  private void neocompat$vehicleHealthPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.VEHICLE_HEALTH, neocompat$invoker()::neocompat$extractVehicleHealth)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractVehicleHealth", at = @At("TAIL"))
  private void neocompat$vehicleHealthPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.VEHICLE_HEALTH, neocompat$invoker()::neocompat$extractVehicleHealth);
  }

  /**
   * 26.4 的 HUD 血条由原版布局直接绘制，Mantle 的 NeoForge 版自定义心形渲染器在这里
   * 会取消原版图层却画不出内容（表现为生存模式没有血条），因此不广播该图层的 Pre 事件，
   * 交给原版渲染；Post 仍然广播，避免影响其他监听器。
   */
  @Inject(method = "extractHearts", at = @At("TAIL"))
  private void neocompat$playerHealthPost(GuiGraphicsExtractor graphics, Player player, int xLeft, int yLineBase,
                                          int healthRowHeight, int heartOffsetIndex, float maxHealth, int currentHealth,
                                          int oldHealth, int totalAbsorption, boolean blink, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.PLAYER_HEALTH, neocompat$invoker()::neocompat$extractPlayerHealth);
  }

  @Inject(method = "extractArmor", at = @At("HEAD"), cancellable = true)
  private static void neocompat$armorPre(GuiGraphicsExtractor graphics, Player player, int yLineBase, int numHealthRows,
                                         int healthRowHeight, int xLeft, CallbackInfo ci) {
    GuiLayer layer = HudLayerCompat.armorLayer(player, yLineBase, numHealthRows, healthRowHeight, xLeft);
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.ARMOR_LEVEL, layer)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractArmor", at = @At("TAIL"))
  private static void neocompat$armorPost(GuiGraphicsExtractor graphics, Player player, int yLineBase, int numHealthRows,
                                          int healthRowHeight, int xLeft, CallbackInfo ci) {
    GuiLayer layer = HudLayerCompat.armorLayer(player, yLineBase, numHealthRows, healthRowHeight, xLeft);
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.ARMOR_LEVEL, layer);
  }

  @Inject(method = "extractFood", at = @At("HEAD"), cancellable = true)
  private void neocompat$foodPre(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.FOOD_LEVEL,
        g -> neocompat$invoker().neocompat$extractFood(g, player, yLineBase, xRight))) {
      ci.cancel();
    }
  }

  @Inject(method = "extractFood", at = @At("TAIL"))
  private void neocompat$foodPost(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.FOOD_LEVEL,
        g -> neocompat$invoker().neocompat$extractFood(g, player, yLineBase, xRight));
  }

  @Inject(method = "extractAirBubbles", at = @At("HEAD"), cancellable = true)
  private void neocompat$airPre(GuiGraphicsExtractor graphics, Player player, int vehicleHearts, int yLineAir, int xRight, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.AIR_LEVEL,
        g -> neocompat$invoker().neocompat$extractAirBubbles(g, player, vehicleHearts, yLineAir, xRight))) {
      ci.cancel();
    }
  }

  @Inject(method = "extractAirBubbles", at = @At("TAIL"))
  private void neocompat$airPost(GuiGraphicsExtractor graphics, Player player, int vehicleHearts, int yLineAir, int xRight, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.AIR_LEVEL,
        g -> neocompat$invoker().neocompat$extractAirBubbles(g, player, vehicleHearts, yLineAir, xRight));
  }

  @Inject(method = "extractOverlayMessage", at = @At("HEAD"), cancellable = true)
  private void neocompat$overlayMessagePre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.OVERLAY_MESSAGE, neocompat$invoker()::neocompat$extractOverlayMessage)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractOverlayMessage", at = @At("TAIL"))
  private void neocompat$overlayMessagePost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.OVERLAY_MESSAGE, neocompat$invoker()::neocompat$extractOverlayMessage);
  }

  @Inject(method = "extractTitle", at = @At("HEAD"), cancellable = true)
  private void neocompat$titlePre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.TITLE, neocompat$invoker()::neocompat$extractTitle)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractTitle", at = @At("TAIL"))
  private void neocompat$titlePost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.TITLE, neocompat$invoker()::neocompat$extractTitle);
  }

  @Inject(method = "extractChat", at = @At("HEAD"), cancellable = true)
  private void neocompat$chatPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.CHAT, neocompat$invoker()::neocompat$extractChat)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractChat", at = @At("TAIL"))
  private void neocompat$chatPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.CHAT, neocompat$invoker()::neocompat$extractChat);
  }

  @Inject(method = "extractScoreboardSidebar", at = @At("HEAD"), cancellable = true)
  private void neocompat$scoreboardPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.SCOREBOARD_SIDEBAR, neocompat$invoker()::neocompat$extractScoreboardSidebar)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractScoreboardSidebar", at = @At("TAIL"))
  private void neocompat$scoreboardPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.SCOREBOARD_SIDEBAR, neocompat$invoker()::neocompat$extractScoreboardSidebar);
  }

  @Inject(method = "extractSleepOverlay", at = @At("HEAD"), cancellable = true)
  private void neocompat$sleepPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.SLEEP_OVERLAY, neocompat$invoker()::neocompat$extractSleepOverlay)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractSleepOverlay", at = @At("TAIL"))
  private void neocompat$sleepPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.SLEEP_OVERLAY, neocompat$invoker()::neocompat$extractSleepOverlay);
  }

  @Inject(method = "extractDemoOverlay", at = @At("HEAD"), cancellable = true)
  private void neocompat$demoPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.DEMO_OVERLAY, neocompat$invoker()::neocompat$extractDemoOverlay)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractDemoOverlay", at = @At("TAIL"))
  private void neocompat$demoPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.DEMO_OVERLAY, neocompat$invoker()::neocompat$extractDemoOverlay);
  }

  @Inject(method = "extractSubtitleOverlay", at = @At("HEAD"), cancellable = true)
  private void neocompat$subtitlePre(GuiGraphicsExtractor graphics, boolean deferRendering, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.SUBTITLE_OVERLAY,
        g -> neocompat$invoker().neocompat$extractSubtitleOverlay(g, deferRendering))) {
      ci.cancel();
    }
  }

  @Inject(method = "extractSubtitleOverlay", at = @At("TAIL"))
  private void neocompat$subtitlePost(GuiGraphicsExtractor graphics, boolean deferRendering, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.SUBTITLE_OVERLAY,
        g -> neocompat$invoker().neocompat$extractSubtitleOverlay(g, deferRendering));
  }

  /** 经验等级是在 {@code extractHotbarAndDecorations} 里静态调用的，用重定向包住它。 */
  @Redirect(
      method = "extractHotbarAndDecorations",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractExperienceLevel(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"))
  private static void neocompat$experienceLevel(GuiGraphicsExtractor graphics, Font font, int level) {
    GuiLayer layer = g -> ContextualBar.extractExperienceLevel(g, font, level);
    boolean canceled = HudLayerCompat.firePre(graphics, VanillaGuiLayers.EXPERIENCE_LEVEL, layer);
    if (!canceled) {
      ContextualBar.extractExperienceLevel(graphics, font, level);
      HudLayerCompat.firePost(graphics, VanillaGuiLayers.EXPERIENCE_LEVEL, layer);
    }
  }
}
