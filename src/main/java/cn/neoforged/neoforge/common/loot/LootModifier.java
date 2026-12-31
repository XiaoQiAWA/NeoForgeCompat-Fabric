package cn.neoforged.neoforge.common.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

/** NeoForge 兼容层：战利品修改器基类。 */
public abstract class LootModifier implements IGlobalLootModifier {
  protected final Optional<Holder<LootItemCondition>> condition;
  protected final int priority;

  protected LootModifier(Optional<Holder<LootItemCondition>> condition, int priority) {
    this.condition = condition;
    this.priority = priority;
  }

  protected LootModifier(LootItemCondition[] conditions, int priority) {
    this(Optional.empty(), priority);
  }

  /**
   * NeoForge 兼容层：条件字段编解码器（单 Holder 或空）。
   *
   * <p>NeoForge 原版通过 {@code LootModifier.codecStart} 复用条件+优先级字段；
   * 原版 26.4 的 DFU 11 无 group API，兼容层改用独立字段编解码器。</p>
   */
  public static Codec<Optional<Holder<LootItemCondition>>> conditionCodec() {
    return LootItemCondition.LIST_CODEC.xmap(
        holderSet -> holderSet.size() == 0 ? Optional.empty() : Optional.of(holderSet.iterator().next()),
        condition -> condition.map(c -> HolderSet.direct(java.util.List.of(c)))
            .orElseGet(() -> HolderSet.direct(java.util.List.of())));
  }

  /**
   * NeoForge 兼容层：优先级字段编解码器。
   */
  public static Codec<Integer> priorityCodec() {
    return Codec.INT;
  }

  @Override
  public final ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
    return condition.isEmpty() || condition.get().value().test(context)
      ? doApply(generatedLoot, context)
      : generatedLoot;
  }

  @Override
  public int priority() {
    return priority;
  }

  protected abstract ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context);

  @Override
  public abstract MapCodec<? extends IGlobalLootModifier> codec();
}
