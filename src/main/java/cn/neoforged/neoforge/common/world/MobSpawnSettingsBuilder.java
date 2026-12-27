package cn.neoforged.neoforge.common.world;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import org.jspecify.annotations.Nullable;

/**
 *  NeoForge 兼容层：生物生成设置构建器。
 */
public class MobSpawnSettingsBuilder {
  private final Map<MobCategory, SpawnerListBuilder> spawnsByCategory = new EnumMap<>(MobCategory.class);
  private final Map<EntityType<?>, MobSpawnSettings.MobSpawnCost> mobSpawnCosts = new LinkedHashMap<>();
  private final Set<MobCategory> typesView = Collections.unmodifiableSet(this.spawnsByCategory.keySet());
  private final Set<EntityType<?>> costView = Collections.unmodifiableSet(this.mobSpawnCosts.keySet());

  public MobSpawnSettingsBuilder(MobSpawnSettings orig) {
    orig.definedCategories().forEach(category -> this.forCategory(category).addAll(orig.getMobsInCategory(category)));
    this.mobSpawnCosts.putAll(orig.allSpawnCosts());
  }

  public Set<MobCategory> getSpawnerTypes() {
    return this.typesView;
  }

  public @Nullable SpawnerListBuilder getSpawner(MobCategory type) {
    return this.spawnsByCategory.get(type);
  }

  /** 获取生成分类对应的列表构建器，不存在时创建（Zeta 在未声明的分类上追加生成时使用）。 */
  public SpawnerListBuilder getOrCreateSpawner(MobCategory type) {
    return this.forCategory(type);
  }

  public Set<EntityType<?>> getEntityTypes() {
    return this.costView;
  }

  public MobSpawnSettings.@Nullable MobSpawnCost getCost(EntityType<?> type) {
    return this.mobSpawnCosts.get(type);
  }

  public MobSpawnSettingsBuilder disablePlayerSpawn() {
    return this;
  }

  public MobSpawnSettingsBuilder removeSpawns(Predicate<Weighted<MobSpawnSettings.SpawnerData>> filter) {
    for (SpawnerListBuilder list : this.spawnsByCategory.values()) {
      list.removeIf(filter);
    }
    return this;
  }

  public MobSpawnSettingsBuilder removeSpawnCost(EntityType<?>... entityTypes) {
    for (EntityType<?> entityType : entityTypes) {
      this.mobSpawnCosts.remove(entityType);
    }
    return this;
  }

  public MobSpawnSettingsBuilder addSpawn(EntityType<?> type, int weight, int minCount, int maxCount) {
    IntProvider count = minCount == maxCount ? ConstantInt.of(minCount) : UniformInt.of(minCount, maxCount);
    return this.addSpawn(type, weight, count);
  }

  public MobSpawnSettingsBuilder addSpawn(EntityType<?> type, int weight, IntProvider count) {
    return this.addSpawn(type, type.getCategory(), weight, count);
  }

  @Deprecated
  public MobSpawnSettingsBuilder addSpawn(EntityType<?> type, MobCategory category, int weight, IntProvider count) {
    this.forCategory(category).add(new MobSpawnSettings.SpawnerData(type, count), weight);
    return this;
  }

  public MobSpawnSettingsBuilder addAllSpawns(MobCategory category, WeightedList<MobSpawnSettings.SpawnerData> spawns) {
    this.forCategory(category).addAll(spawns);
    return this;
  }

  public MobSpawnSettingsBuilder noSpawns(MobCategory category) {
    this.spawnsByCategory.put(category, new SpawnerListBuilder());
    return this;
  }

  public MobSpawnSettingsBuilder dontOverride(MobCategory category) {
    this.spawnsByCategory.remove(category);
    return this;
  }

  public MobSpawnSettingsBuilder addMobSpawnCost(EntityType<?> type, double charge, double energyBudget) {
    this.mobSpawnCosts.put(type, new MobSpawnSettings.MobSpawnCost(energyBudget, charge));
    return this;
  }

  /** 兼容旧版 NeoForge 与 Zeta 的调用名，参数含义与 {@link #addMobSpawnCost} 相同。 */
  public MobSpawnSettingsBuilder addMobCharge(EntityType<?> type, double charge, double energyBudget) {
    return this.addMobSpawnCost(type, charge, energyBudget);
  }

  public MobSpawnSettingsBuilder addAllCosts(Map<EntityType<?>, MobSpawnSettings.MobSpawnCost> costs) {
    this.mobSpawnCosts.putAll(costs);
    return this;
  }

  public MobSpawnSettings build() {
    MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();
    for (Map.Entry<MobCategory, SpawnerListBuilder> entry : this.spawnsByCategory.entrySet()) {
      builder.addAllSpawns(entry.getKey(), entry.getValue().build());
    }
    builder.addAllCosts(this.mobSpawnCosts);
    return builder.build();
  }

  private SpawnerListBuilder forCategory(MobCategory category) {
    return this.spawnsByCategory.computeIfAbsent(category, ignored -> new SpawnerListBuilder());
  }

  /** 可增删条目的生成列表构建器，对应 NeoForge 对原版 {@code WeightedList.Builder} 的扩展。 */
  public static final class SpawnerListBuilder {
    private final List<Weighted<MobSpawnSettings.SpawnerData>> list = new ArrayList<>();

    public SpawnerListBuilder add(MobSpawnSettings.SpawnerData item) {
      return this.add(item, 1);
    }

    public SpawnerListBuilder add(MobSpawnSettings.SpawnerData item, int weight) {
      this.list.add(new Weighted<>(item, weight));
      return this;
    }

    public SpawnerListBuilder add(Weighted<MobSpawnSettings.SpawnerData> item) {
      this.list.add(item);
      return this;
    }

    public SpawnerListBuilder addAll(WeightedList<MobSpawnSettings.SpawnerData> other) {
      this.list.addAll(other.unwrap());
      return this;
    }

    public SpawnerListBuilder addAll(Collection<Weighted<MobSpawnSettings.SpawnerData>> other) {
      this.list.addAll(other);
      return this;
    }

    public boolean remove(Weighted<MobSpawnSettings.SpawnerData> item) {
      return this.list.remove(item);
    }

    public boolean remove(MobSpawnSettings.SpawnerData item) {
      return this.list.removeIf(weighted -> weighted.value().equals(item));
    }

    public boolean removeIf(Predicate<Weighted<MobSpawnSettings.SpawnerData>> filter) {
      return this.list.removeIf(filter);
    }

    public List<Weighted<MobSpawnSettings.SpawnerData>> getList() {
      return this.list;
    }

    public boolean isEmpty() {
      return this.list.isEmpty();
    }

    public WeightedList<MobSpawnSettings.SpawnerData> build() {
      return WeightedList.of(new ArrayList<>(this.list));
    }
  }
}
