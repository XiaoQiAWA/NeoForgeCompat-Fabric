package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import cn.neoforged.neoforge.client.event.ScreenEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** (Freecode) 容器界面在绘制完内容后广播 ScreenEvent.Render.Foreground。 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
  @Inject(method = "extractRenderState",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractContents(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", shift = At.Shift.AFTER))
  private void neocompat$fireRenderForeground(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    NeoForgeRegistrationBridge.post(new ScreenEvent.Render.Foreground((AbstractContainerScreen<?>) (Object) this, graphics));
  }
}
