package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.PreeditEvent;
import cn.neoforged.neoforge.client.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** (Freecode) 桥接 InputEvent.Key 与 ScreenEvent 的键盘/字符/预编辑事件。 */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
  @Unique private boolean neocompat$screenHandledKey;

  @WrapMethod(method = "keyPress")
  private void neocompat$wrapKeyPress(long handle, int action, KeyEvent event, Operation<Void> original) {
    this.neocompat$screenHandledKey = false;
    original.call(handle, action, event);
    if (!this.neocompat$screenHandledKey) {
      ClientHooks.onKeyInput(event, action);
    }
  }

  @WrapOperation(method = "keyPress",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyReleased(Lnet/minecraft/client/input/KeyEvent;)Z"))
  private boolean neocompat$wrapKeyReleased(Screen screen, KeyEvent event, Operation<Boolean> original) {
    boolean handled = ClientHooks.onScreenKeyReleasedPre(screen, event)
        || original.call(screen, event)
        || ClientHooks.onScreenKeyReleasedPost(screen, event);
    if (handled) {
      this.neocompat$screenHandledKey = true;
    }
    return handled;
  }

  @WrapOperation(method = "keyPress",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"))
  private boolean neocompat$wrapKeyPressed(Screen screen, KeyEvent event, Operation<Boolean> original) {
    boolean handled = ClientHooks.onScreenKeyPressedPre(screen, event)
        || original.call(screen, event)
        || ClientHooks.onScreenKeyPressedPost(screen, event);
    if (handled) {
      this.neocompat$screenHandledKey = true;
    }
    return handled;
  }

  @WrapOperation(method = "charTyped",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;charTyped(Lnet/minecraft/client/input/CharacterEvent;)Z"))
  private boolean neocompat$wrapCharTyped(Screen screen, CharacterEvent event, Operation<Boolean> original) {
    if (ClientHooks.onScreenCharTypedPre(screen, event)) {
      return true;
    }
    boolean handled = original.call(screen, event);
    if (!handled) {
      ClientHooks.onScreenCharTypedPost(screen, event);
    }
    return handled;
  }

  @WrapOperation(method = "submitPreeditEvent",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/events/GuiEventListener;preeditUpdated(Lnet/minecraft/client/input/PreeditEvent;)Z"))
  private static boolean neocompat$wrapPreedit(GuiEventListener element, PreeditEvent event, Operation<Boolean> original) {
    if (element instanceof Screen screen && ClientHooks.onScreenPreeditPre(screen, event)) {
      return true;
    }
    boolean handled = original.call(element, event);
    if (handled) {
      return true;
    }
    if (element instanceof Screen screen) {
      ClientHooks.onScreenPreeditPost(screen, event);
    }
    return false;
  }
}
