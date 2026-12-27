package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import cn.neoforged.neoforge.client.ClientHooks;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** (Freecode) 桥接 InputEvent.MouseButton 与 ScreenEvent 的鼠标点击/释放/拖动/滚动事件。 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
  @Inject(method = "onButton",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;overlay()Lnet/minecraft/client/gui/screens/Overlay;", ordinal = 0, shift = At.Shift.BEFORE),
    cancellable = true)
  private void neocompat$fireMouseButtonPre(long handle, MouseButtonInfo rawButtonInfo, int action, CallbackInfo ci) {
    if (ClientHooks.onMouseButtonPre(rawButtonInfo, action)) {
      ci.cancel();
    }
  }

  @Inject(method = "onButton", at = @At("RETURN"))
  private void neocompat$fireMouseButtonPost(long handle, MouseButtonInfo rawButtonInfo, int action, CallbackInfo ci) {
    ClientHooks.onMouseButtonPost(rawButtonInfo, action);
  }

  @WrapOperation(method = "onButton",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"))
  private boolean neocompat$wrapMouseClicked(Screen screen, MouseButtonEvent event, boolean doubleClick, Operation<Boolean> original) {
    if (ClientHooks.onScreenMouseClickedPre(screen, event, doubleClick)) {
      return true;
    }
    boolean handled = original.call(screen, event, doubleClick);
    return ClientHooks.onScreenMouseClickedPost(screen, event, doubleClick, handled);
  }

  @WrapOperation(method = "onButton",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseReleased(Lnet/minecraft/client/input/MouseButtonEvent;)Z"))
  private boolean neocompat$wrapMouseReleased(Screen screen, MouseButtonEvent event, Operation<Boolean> original) {
    if (ClientHooks.onScreenMouseReleasedPre(screen, event)) {
      return true;
    }
    boolean handled = original.call(screen, event);
    return ClientHooks.onScreenMouseReleasedPost(screen, event, handled);
  }

  @WrapOperation(method = "onScroll",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseScrolled(DDDD)Z"))
  private boolean neocompat$wrapMouseScrolled(Screen screen, double mouseX, double mouseY, double deltaX, double deltaY, Operation<Boolean> original) {
    MouseHandler self = (MouseHandler) (Object) this;
    if (ClientHooks.onScreenMouseScrollPre(self, screen, deltaX, deltaY)) {
      return true;
    }
    boolean handled = original.call(screen, mouseX, mouseY, deltaX, deltaY);
    if (!handled) {
      ClientHooks.onScreenMouseScrollPost(self, screen, deltaX, deltaY);
    }
    return handled;
  }

  @WrapOperation(method = "onScroll",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/ScrollWheelHandler;onMouseScroll(DD)Lorg/joml/Vector2i;"))
  private Vector2i neocompat$wrapScrollInGame(ScrollWheelHandler handler, double deltaX, double deltaY, Operation<Vector2i> original) {
    Vector2i wheelXY = original.call(handler, deltaX, deltaY);
    if (ClientHooks.onMouseScroll((MouseHandler) (Object) this, deltaX, deltaY, wheelXY)) {
      return new Vector2i(0, 0);
    }
    return wheelXY;
  }

  @WrapOperation(method = "handleAccumulatedMovement",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseDragged(Lnet/minecraft/client/input/MouseButtonEvent;DD)Z"))
  private boolean neocompat$wrapMouseDragged(Screen screen, MouseButtonEvent event, double dragX, double dragY, Operation<Boolean> original) {
    if (ClientHooks.onScreenMouseDragPre(screen, event, dragX, dragY)) {
      return true;
    }
    boolean handled = original.call(screen, event, dragX, dragY);
    if (!handled) {
      ClientHooks.onScreenMouseDragPost(screen, event, dragX, dragY);
    }
    return handled;
  }
}
