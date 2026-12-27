package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import cn.neoforged.neoforge.client.event.ScreenEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** (Freecode) 带配方书的容器界面在绘制完配方书后广播 ScreenEvent.Render.Foreground。 */
@Mixin(AbstractRecipeBookScreen.class)
public abstract class AbstractRecipeBookScreenMixin {
  @Inject(method = "extractRenderState",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", shift = At.Shift.AFTER))
  private void neocompat$fireRenderForeground(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    NeoForgeRegistrationBridge.post(new ScreenEvent.Render.Foreground((AbstractRecipeBookScreen<?>) (Object) this, graphics));
  }
}
