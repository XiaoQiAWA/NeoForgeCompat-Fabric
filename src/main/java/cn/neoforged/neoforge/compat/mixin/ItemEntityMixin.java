package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.UUID;

/**  掉落物拾取事件。 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
  @Shadow
  private int pickupDelay;

  @Shadow
  @Nullable
  private UUID target;

  @WrapMethod(method = "playerTouch")
  private void neocompat$playerTouch(Player player, Operation<Void> original) {
    ItemEntity self = (ItemEntity) (Object) this;
    if (self.level().isClientSide()) {
      return;
    }
    ItemStack itemStack = self.getItem();
    Item item = itemStack.getItem();
    int orgCount = itemStack.getCount();
    net.minecraft.util.TriState result = EventHooks.fireItemPickupPre(self, player).canPickup();
    if (result == net.minecraft.util.TriState.FALSE) {
      return;
    }
    ItemStack originalCopy = itemStack.copy();
    if ((result == net.minecraft.util.TriState.TRUE || this.pickupDelay == 0 && (this.target == null || this.target.equals(player.getUUID())))
        && player.getInventory().add(itemStack)) {
      EventHooks.fireItemPickupPost(self, player, originalCopy);
      orgCount = originalCopy.getCount() - itemStack.getCount();
      player.take(self, orgCount);
      if (itemStack.isEmpty()) {
        self.discard();
        itemStack.setCount(orgCount);
      }
      player.awardStat(Stats.ITEM_PICKED_UP.get(item), orgCount);
      player.onItemPickup(self);
    }
  }
}
