package cn.neoforged.neoforge.client.extensions.common;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import cn.neoforged.neoforge.client.ClientHooks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.renderer.special.SpecialModelRenderer;

import javax.annotation.Nullable;

/**
 * NeoForge 兼容层：物品的客户端扩展。
 *
 * <p>按物品查询已注册的扩展，未注册时回退到默认实现。</p>
 */
public interface IClientItemExtensions {
  IClientItemExtensions DEFAULT = new IClientItemExtensions() {
  };

  static IClientItemExtensions of(ItemStack stack) {
    return ClientExtensionsManager.item(stack.getItem());
  }

  /** 返回物品使用的字体，{@code null} 表示使用原版字体。 */
  @Nullable
  default Font getFont(ItemStack stack, FontContext context) {
    return null;
  }

  /** 手臂持物时使用的姿态，{@code null} 表示使用原版行为。 */
  @Nullable
  default HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
    return null;
  }

  /** 第一人称手持物变换；返回 {@code true} 表示跳过原版变换。 */
  default boolean applyForgeHandTransform(PoseStack poseStack, PlayerRenderState playerRenderState, HumanoidArm arm,
                                          ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
    return false;
  }

  /**  盔甲模型：返回该物品穿在身上时使用的模型。 */
  default Model getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
    return original;
  }

  /**  盔甲模型通用入口；替换 HumanoidModel 时自动复制原模型属性。 */
  default Model getGenericArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
    Model replacement = getHumanoidArmorModel(itemStack, layerType, original);
    if (replacement != original) {
      if (original instanceof HumanoidModel<?> originalHumanoid && replacement instanceof HumanoidModel<?> replacementHumanoid) {
        ClientHooks.copyModelProperties(originalHumanoid, replacementHumanoid);
      }
      return replacement;
    }
    return original;
  }

  /** 盔甲层的染色，返回 0 表示跳过该层渲染。 */
  default int getArmorLayerTintColor(ItemStack stack, EquipmentClientInfo.Layer layer, int layerIdx, int fallbackColor) {
    return fallbackColor;
  }

  /** 盔甲层默认染色（传入 {@link #getArmorLayerTintColor} 的 fallbackColor）。 */
  default int getDefaultDyeColor(ItemStack stack) {
    return DyedItemColor.getOrDefault(stack, 0);
  }

  /** 盔甲层贴图，{@code null} 表示使用原版贴图。 */
  @Nullable
  default net.minecraft.resources.Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
                                                            EquipmentClientInfo.Layer layer,
                                                            net.minecraft.resources.Identifier fallback) {
    return null;
  }

  /** 26.4 中替代旧版 BEWLR 的特殊模型渲染器；{@code null} 表示使用普通物品模型。 */
  @Nullable
  default SpecialModelRenderer<?> getSpecialModelRenderer(ItemStack stack) {
    return null;
  }

  /** 字体使用场景。 */
  enum FontContext {
    TOOLTIP,
    GUI,
    ITEM_COUNT,
    SELECTED_ITEM_NAME
  }
}
