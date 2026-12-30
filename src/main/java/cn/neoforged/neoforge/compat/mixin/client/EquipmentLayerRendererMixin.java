package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.client.ClientHooks;
import cn.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**  盔甲渲染前允许物品替换盔甲模型（IClientItemExtensions.getGenericArmorModel）与盔甲贴图（getArmorTexture）。 */
@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {
  @ModifyVariable(method = "renderLayers", at = @At("HEAD"), argsOnly = true, index = 3)
  private <S> Model<? super S> neocompat$getGenericArmorModel(Model<? super S> model,
      @Local(argsOnly = true) EquipmentClientInfo.LayerType layerType,
      @Local(argsOnly = true) ItemStack itemStack) {
    return IClientItemExtensions.of(itemStack).getGenericArmorModel(itemStack, layerType, model);
  }

  // (Freecode) 26.4: 允许 IClientItemExtensions 覆盖装备层的贴图位置
  @ModifyExpressionValue(
      method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I",
      at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;"))
  private Object neocompat$getArmorTexture(Object original,
      @Local(argsOnly = true) EquipmentClientInfo.LayerType layerType,
      @Local(argsOnly = true) ItemStack itemStack,
      @Local EquipmentClientInfo.Layer layer) {
    return ClientHooks.getArmorTexture(itemStack, layerType, layer, (Identifier) original);
  }
}
