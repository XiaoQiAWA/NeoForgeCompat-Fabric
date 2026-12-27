package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.CommonHooks;
import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.compat.AnvilMenuExt;
import cn.neoforged.neoforge.event.entity.player.AnvilRepairEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**  把 {@code AnvilMenu} 的计算/取走流程桥接到铁砧事件。 */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin implements AnvilMenuExt {
  @Shadow
  private int repairItemCountCost;

  @Shadow
  @Final
  private DataSlot cost;

  @Shadow
  @Nullable
  private String itemName;

  /**  当前铁砧的损坏几率，供 onTake 中的随机数比较使用。 */
  @Unique
  private static final ThreadLocal<Float> neocompat$breakChance = new ThreadLocal<>();

  @Override
  public int neocompat$getCost() {
    return this.cost.get();
  }

  @Unique
  private ItemCombinerMenuAccessor neocompat$menu() {
    return (ItemCombinerMenuAccessor) (Object) this;
  }

  @Override
  public void neocompat$setCost(int cost) {
    this.cost.set(cost);
  }

  @Override
  public int neocompat$getRepairItemCountCost() {
    return this.repairItemCountCost;
  }

  @Override
  public void neocompat$setRepairItemCountCost(int count) {
    this.repairItemCountCost = count;
  }

  @WrapMethod(method = "createResult")
  private void neocompat$onCreateResult(Operation<Void> original) {
    original.call();
    ItemCombinerMenuAccessor menu = this.neocompat$menu();
    CommonHooks.onAnvilUpdate((AnvilMenu) (Object) this, menu.neocompat$getInputSlots().getItem(0),
        menu.neocompat$getInputSlots().getItem(1), menu.neocompat$getResultSlots(), this.itemName,
        menu.neocompat$getPlayer());
  }

  @WrapMethod(method = "onTake")
  private void neocompat$onTake(Player player, ItemStack carried, Operation<Void> original) {
    Container inputSlots = this.neocompat$menu().neocompat$getInputSlots();
    ItemStack left = inputSlots.getItem(0).copy();
    ItemStack right = inputSlots.getItem(1).copy();
    AnvilRepairEvent event = new AnvilRepairEvent(player, left, right, carried.copy());
    NeoForge.EVENT_BUS.post(event);
    Float previous = neocompat$breakChance.get();
    neocompat$breakChance.set(event.getBreakChance());
    try {
      original.call(player, carried);
    } finally {
      if (previous == null) {
        neocompat$breakChance.remove();
      } else {
        neocompat$breakChance.set(previous);
      }
    }
  }

  /**  用事件里的损坏几率替换原版 {@code 0.12F} 的比较结果。 */
  @WrapOperation(
      // (Freecode) 26.4 中损坏判定位于 onTake 的静态 lambda 方法内
      method = "lambda$onTake$0",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextFloat()F"))
  private static float neocompat$breakChanceRandom(RandomSource random, Operation<Float> original) {
    float rolled = original.call(random);
    Float chance = neocompat$breakChance.get();
    if (chance == null) {
      return rolled;
    }
    return rolled < chance ? 0.0F : 1.0F;
  }
}
