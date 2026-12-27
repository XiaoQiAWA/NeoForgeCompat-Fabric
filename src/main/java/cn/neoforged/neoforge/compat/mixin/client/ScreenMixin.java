package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import cn.neoforged.neoforge.client.event.ScreenEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Consumer;

/** (Freecode) 桥接 ScreenEvent.Init 与 ScreenEvent.Render.Background/Foreground 到原版 Screen。 */
@Mixin(Screen.class)
public abstract class ScreenMixin {
  @Shadow @Final private List<GuiEventListener> children;
  @Shadow @Final private List<NarratableEntry> narratables;
  @Shadow @Final private List<Renderable> renderables;
  @Shadow @Final private List<Updatable> updatables;
  @Shadow protected abstract void removeWidget(GuiEventListener widget);

  @Unique private boolean neocompat$initCanceled;

  @Unique
  private void neocompat$addEventWidget(GuiEventListener listener) {
    if (listener instanceof Renderable renderable) {
      this.renderables.add(renderable);
    }
    if (listener instanceof NarratableEntry narratable) {
      this.narratables.add(narratable);
    }
    if (listener instanceof Updatable updatable) {
      this.updatables.add(updatable);
    }
    this.children.add(listener);
  }

  @Unique
  private Consumer<GuiEventListener> neocompat$addConsumer() {
    return this::neocompat$addEventWidget;
  }

  @Unique
  private Consumer<GuiEventListener> neocompat$removeConsumer() {
    return this::removeWidget;
  }

  @WrapOperation(method = {"init(II)V", "rebuildWidgets()V"},
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init()V"))
  private void neocompat$wrapInit(Screen instance, Operation<Void> original) {
    ScreenEvent.Init.Pre event = new ScreenEvent.Init.Pre(instance, this.children, neocompat$addConsumer(), neocompat$removeConsumer());
    NeoForgeRegistrationBridge.post(event);
    this.neocompat$initCanceled = event.isCanceled();
    if (!event.isCanceled()) {
      original.call(instance);
    }
  }

  @WrapOperation(method = {"init(II)V", "rebuildWidgets()V"},
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;setInitialFocus()V"))
  private void neocompat$wrapSetInitialFocus(Screen instance, Operation<Void> original) {
    if (!this.neocompat$initCanceled) {
      original.call(instance);
    }
    this.neocompat$initCanceled = false;
    NeoForgeRegistrationBridge.post(new ScreenEvent.Init.Post(instance, this.children, neocompat$addConsumer(), neocompat$removeConsumer()));
  }

  @Inject(method = "extractRenderStateWithTooltipAndSubtitles",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", shift = At.Shift.AFTER))
  private void neocompat$fireRenderBackground(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    Screen self = (Screen) (Object) this;
    NeoForgeRegistrationBridge.post(new ScreenEvent.Render.Background(self, graphics));
  }

  @Inject(method = "extractRenderStateWithTooltipAndSubtitles",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", shift = At.Shift.AFTER))
  private void neocompat$fireRenderForeground(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    Screen self = (Screen) (Object) this;
    if (!(self instanceof AbstractContainerScreen<?>)) {
      NeoForgeRegistrationBridge.post(new ScreenEvent.Render.Foreground(self, graphics));
    }
  }
}
