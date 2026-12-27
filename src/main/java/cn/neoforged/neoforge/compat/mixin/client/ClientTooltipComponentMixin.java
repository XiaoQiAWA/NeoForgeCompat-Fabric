package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import cn.neoforged.neoforge.client.gui.ClientTooltipComponentManager;
import org.spongepowered.asm.mixin.Mixin;

/** (Freecode) ClientTooltipComponent.create 遇到未识别的组件时回退查询已注册的客户端组件工厂。 */
@Mixin(ClientTooltipComponent.class)
public interface ClientTooltipComponentMixin {
  @WrapMethod(method = "create(Lnet/minecraft/world/inventory/tooltip/TooltipComponent;)Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipComponent;")
  private static ClientTooltipComponent neocompat$createTooltipComponent(TooltipComponent component, Operation<ClientTooltipComponent> original) {
    try {
      return original.call(component);
    } catch (IllegalArgumentException e) {
      ClientTooltipComponent compat = ClientTooltipComponentManager.createClientTooltipComponent(component);
      if (compat != null) {
        return compat;
      }
      throw e;
    }
  }
}
