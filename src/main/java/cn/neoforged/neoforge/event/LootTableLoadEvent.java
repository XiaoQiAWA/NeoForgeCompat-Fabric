package cn.neoforged.neoforge.event;

import java.util.Objects;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import org.jspecify.annotations.Nullable;

/** NeoForge 兼容层：战利品表加载事件。取消时该战利品表按空表处理。 */
public class LootTableLoadEvent extends Event implements ICancellableEvent {
  private final HolderGetter.@Nullable Provider registries;
  private final Identifier name;
  private LootTable table;
  @Nullable
  private ResourceKey<LootTable> key;

  public LootTableLoadEvent(Identifier name, LootTable table) {
    this(null, name, table);
  }

  public LootTableLoadEvent(HolderGetter.@Nullable Provider registries, Identifier name, LootTable table) {
    this.registries = registries;
    this.name = name;
    this.table = table;
  }

  public HolderGetter.@Nullable Provider getRegistries() {
    return registries;
  }

  public Identifier getName() {
    return name;
  }

  public ResourceKey<LootTable> getKey() {
    if (key == null) {
      key = ResourceKey.create(Registries.LOOT_TABLE, name);
    }
    return key;
  }

  public LootTable getTable() {
    return table;
  }

  /**  允许监听器替换要加载的战利品表。 */
  public void setTable(LootTable table) {
    this.table = Objects.requireNonNull(table);
  }
}
