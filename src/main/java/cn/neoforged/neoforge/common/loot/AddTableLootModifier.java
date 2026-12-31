package cn.neoforged.neoforge.common.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.ApiStatus;

import java.util.Optional;

/**
 * NeoForge 兼容层：添加战利品表的全局战利品修改器。
 *
 * <p>掷一次子战利品表并把结果加入被修改的战利品；子表不再运行战利品修改器。</p>
 *
 * @see cn.neoforged.neoforge.common.NeoForgeMod#ADD_TABLE_LOOT_MODIFIER_TYPE
 */
public class AddTableLootModifier extends LootModifier {
  /**
   * @see cn.neoforged.neoforge.common.NeoForgeMod#ADD_TABLE_LOOT_MODIFIER_TYPE
   */
  @ApiStatus.Internal
  public static final MapCodec<AddTableLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
      .group(
          LootModifier.conditionCodec().fieldOf("conditions").forGetter(m -> m.condition),
          LootModifier.priorityCodec().fieldOf("priority").forGetter(m -> m.priority),
          ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("table").forGetter(AddTableLootModifier::table))
      .apply(instance, AddTableLootModifier::new));

  private final ResourceKey<LootTable> table;

  public AddTableLootModifier(Optional<Holder<LootItemCondition>> condition, int priority, ResourceKey<LootTable> table) {
    super(condition, priority);
    this.table = table;
  }

  public ResourceKey<LootTable> table() {
    return this.table;
  }

  @SuppressWarnings("deprecation")
  @Override
  protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
    context.getResolver().lookupOrThrow(Registries.LOOT_TABLE).get(this.table).ifPresent(extraTable -> {
      // Don't run loot modifiers for subtables;
      // the added loot will be modifiable by downstream loot modifiers modifying the target table,
      // so if we modify it here then it could get modified twice.
      extraTable.value().getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), generatedLoot::add));
    });
    return generatedLoot;
  }

  @Override
  public MapCodec<? extends IGlobalLootModifier> codec() {
    return cn.neoforged.neoforge.common.NeoForgeMod.ADD_TABLE_LOOT_MODIFIER_TYPE.get();
  }
}
