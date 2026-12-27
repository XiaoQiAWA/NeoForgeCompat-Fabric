package cn.neoforged.neoforge.common.util;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.Nullable;

/**
 * (Freecode) 生成属性提示框时使用的扩展 {@link TooltipContext}，移植自 NeoForge 26.4。
 * 26.4 原版 {@link Item.TooltipContext} 不再提供 level()/player()，这里作为默认方法补充为可空。
 */
public interface AttributeTooltipContext extends Item.TooltipContext {
  TooltipDisplay tooltipDisplay();

  TooltipFlag flag();

  /**  26.4 原版 TooltipContext 已移除 level()，保留兼容访问器。 */
  default @Nullable Level level() {
    return null;
  }

  /**  26.4 原版 TooltipContext 已移除 player()，保留兼容访问器。 */
  default @Nullable Player player() {
    return null;
  }

  static AttributeTooltipContext of(@Nullable Player player, Item.TooltipContext itemCtx,
                                    TooltipDisplay tooltipDisplay, TooltipFlag flag) {
    return new AttributeTooltipContext() {
      @Override
      public @Nullable Provider registries() {
        return itemCtx.registries();
      }

      @Override
      public float tickRate() {
        return itemCtx.tickRate();
      }

      @Override
      public @Nullable MapItemSavedData mapData(MapId id) {
        return itemCtx.mapData(id);
      }

      @Override
      public boolean isPeaceful() {
        return itemCtx.isPeaceful();
      }

      @Override
      public @Nullable Level level() {
        return itemCtx instanceof AttributeTooltipContext attr ? attr.level() : null;
      }

      @Override
      public @Nullable Player player() {
        return player;
      }

      @Override
      public TooltipDisplay tooltipDisplay() {
        return tooltipDisplay;
      }

      @Override
      public TooltipFlag flag() {
        return flag;
      }
    };
  }
}
