package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**  盔甲渲染前允许物品替换盔甲模型（IClientItemExtensions.getGenericArmorModel）。 */
@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {
  @ModifyVariable(method = "renderLayers", at = @At("HEAD"), argsOnly = true, index = 3)
  private <S> Model<? super S> neocompat$getGenericArmorModel(Model<? super S> model,
      @Local(argsOnly = true) EquipmentClientInfo.LayerType layerType,
      @Local(argsOnly = true) ItemStack itemStack) {
    return IClientItemExtensions.of(itemStack).getGenericArmorModel(itemStack, layerType, model);
  }
}
