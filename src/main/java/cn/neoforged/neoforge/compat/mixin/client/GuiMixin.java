package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.jtracy.Section;
import com.mojang.jtracy.SectionCategory;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.InputType;
import net.minecraft.util.DevUtil;
import cn.neoforged.neoforge.client.ClientHooks;
import cn.neoforged.neoforge.client.event.ScreenEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** (Freecode) 为界面渲染包上 ScreenEvent.Render.Pre/Post，并在切换界面时触发 Opening/Closing。 */
@Mixin(Gui.class)
public abstract class GuiMixin {
  @Shadow @Final private static Logger LOGGER;
  @Shadow @Final private static SectionCategory TRACY_CURRENT_SCREEN;
  @Shadow @Final private Minecraft minecraft;
  @Shadow @Final public Hud hud;
  @Shadow private @Nullable Section screenTracySection;
  @Shadow private @Nullable Screen screen;
  @Shadow private boolean clientLevelTeardownInProgress;

  @WrapOperation(method = "extractRenderState",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
  private void neocompat$wrapExtractScreen(Screen instance, GuiGraphicsExtractor graphics, Operation<Void> original) {
    ClientHooks.extractScreen(instance, graphics, g -> original.call(instance, g));
  }

  @WrapMethod(method = "setScreen")
  private void neocompat$setScreen(@Nullable Screen newScreen, Operation<Void> original) {
    Screen oldScreen = this.screen;
    boolean hadScreenOpen = oldScreen != null;
    if (DevUtil.IS_RUNNING_IN_IDE && Thread.currentThread() != this.minecraft.getRunningThread()) {
      LOGGER.error("setScreen called from non-game thread");
    }

    if (this.screenTracySection != null) {
      this.screenTracySection.close();
      this.screenTracySection = null;
    }

    if (!hadScreenOpen) {
      this.minecraft.setLastInputType(InputType.MOUSE);
    }

    if (newScreen == null) {
      if (this.clientLevelTeardownInProgress) {
        throw new IllegalStateException("Trying to return to in-game GUI during disconnection");
      }
      if (this.minecraft.level == null) {
        newScreen = new TitleScreen();
      } else if (this.minecraft.player.isDeadOrDying()) {
        if (this.minecraft.player.shouldShowDeathScreen()) {
          newScreen = new DeathScreen(null, this.minecraft.level.getLevelData().isHardcore(), this.minecraft.player);
        } else {
          this.minecraft.player.respawn();
        }
      } else {
        newScreen = this.hud.getChat().restoreChatScreen();
      }
    } else if (!hadScreenOpen && this.minecraft.gameMode != null) {
      this.minecraft.gameMode.stopDestroyBlock();
    }

    if (newScreen != null) {
      ScreenEvent.Opening event = new ScreenEvent.Opening(oldScreen, newScreen);
      NeoForgeRegistrationBridge.post(event);
      if (event.isCanceled()) {
        return;
      }
      newScreen = event.getNewScreen();
    }
    if (oldScreen != null && newScreen != oldScreen) {
      NeoForgeRegistrationBridge.post(new ScreenEvent.Closing(oldScreen));
      if (oldScreen.isInputCaptured()) {
        oldScreen.clearFocus();
      }
      this.minecraft.textInputManager().stopTextInput();
      oldScreen.removed();
    }

    this.screen = newScreen;
    if (newScreen != null) {
      newScreen.added();
      String name = newScreen.getTitle().getString();
      this.screenTracySection = TRACY_CURRENT_SCREEN.enterSection(name.isBlank() ? newScreen.getClass().getSimpleName() : name);
    }

    if (newScreen != null) {
      this.minecraft.mouseHandler.releaseMouse();
      KeyMapping.releaseAll();
      newScreen.init(this.minecraft.getWindow().getGuiScaledWidth(), this.minecraft.getWindow().getGuiScaledHeight());
    } else {
      this.minecraft.textInputManager().stopTextInput();
      if (this.minecraft.level != null) {
        KeyMapping.restoreToggleStatesOnScreenClosed();
      }
      this.minecraft.getSoundManager().resume();
      this.minecraft.mouseHandler.grabMouse();
    }

    this.minecraft.mouseHandler.resyncMousePosition();
    this.minecraft.updateTitle();
  }
}
