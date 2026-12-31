package cn.neoforged.neoforge.common.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * NeoForge 兼容层：属性工具。
 *
 * <p>NeoForge 把原版属性 id 提取为常量；兼容层保留这些常量、查找入口与属性提示钩子。</p>
 */
public final class AttributeUtil {
  /** 原版基础攻击伤害属性 id。 */
  public static final Identifier BASE_ATTACK_DAMAGE_ID = Identifier.fromNamespaceAndPath("minecraft", "attack_damage");
  /** 原版基础攻击速度属性 id。 */
  public static final Identifier BASE_ATTACK_SPEED_ID = Identifier.fromNamespaceAndPath("minecraft", "attack_speed");
  /** 原版实体交互距离属性 id。 */
  public static final Identifier BASE_ENTITY_REACH_ID = Identifier.fromNamespaceAndPath("minecraft", "entity_interaction_range");

  /** 实体类型属性名。 */
  public static String getAttributeTypeName(Object attribute) {
    return String.valueOf(attribute);
  }

  /** 查找属性。 */
  public static Attribute findAttribute(String id) {
    Identifier identifier = Identifier.tryParse(id);
    return identifier == null ? null : BuiltInRegistries.ATTRIBUTE.get(identifier).map(net.minecraft.core.Holder.Reference::value).orElse(null);
  }

  /**
   * 为物品栈添加属性修饰符提示行，并广播 {@code AddAttributeTooltipsEvent}。
   *
   * @param stack          物品栈
   * @param tooltip        提示行消费者
   * @param tooltipDisplay 提示显示设置
   * @param ctx            提示上下文
   */
  public static void addAttributeTooltips(ItemStack stack, Consumer<Component> tooltip, TooltipDisplay tooltipDisplay, AttributeTooltipContext ctx) {
    if (tooltipDisplay.shows(DataComponents.ATTRIBUTE_MODIFIERS)) {
      applyModifierTooltips(stack, tooltip, ctx);
    }
    cn.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
        new cn.neoforged.neoforge.event.AddAttributeTooltipsEvent(stack, tooltip, ctx));
  }

  /**
   * 应用物品栈上所有属性修饰符的提示。
   */
  private static void applyModifierTooltips(ItemStack stack, Consumer<Component> tooltip, AttributeTooltipContext ctx) {
    var modifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
    for (var equipmentSlot : net.minecraft.world.entity.EquipmentSlotGroup.values()) {
      modifiers.forEach(equipmentSlot, (attribute, modifier, display) -> 
          display.apply(tooltip, ctx.player(), attribute, modifier));
    }
  }

  private AttributeUtil() {
  }
}
