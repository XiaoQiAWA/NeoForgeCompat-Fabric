package cn.neoforged.neoforge.common.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import cn.neoforged.neoforge.compat.CompatGenerationSettingsBridge;
import cn.neoforged.neoforge.compat.CompatSpawnSettingsBridge;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.modifier.MobSpawnSettingsModifier;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import org.jspecify.annotations.Nullable;

/**
 *  NeoForge 兼容层：保存并构建可被生物群系修改器修改的生物群系信息。
 */
public class ModifiableBiomeInfo {
  private final BiomeInfo originalBiomeInfo;
  @Nullable
  private BiomeInfo modifiedBiomeInfo;

  public ModifiableBiomeInfo(BiomeInfo originalBiomeInfo) {
    this.originalBiomeInfo = originalBiomeInfo;
  }

  public BiomeInfo get() {
    return this.modifiedBiomeInfo == null ? this.originalBiomeInfo : this.modifiedBiomeInfo;
  }

  public BiomeInfo getOriginalBiomeInfo() {
    return this.originalBiomeInfo;
  }

  public @Nullable BiomeInfo getModifiedBiomeInfo() {
    return this.modifiedBiomeInfo;
  }

  /**
   * 原始生物群系数据与修改器构建入口。
   *
   * @param climateSettings    气候与温度设置
   * @param attributes         环境属性
   * @param effects            视觉效果
   * @param generationSettings 世界生成特征与雕刻器
   */
  public record BiomeInfo(Biome.ClimateSettings climateSettings, EnvironmentAttributeMap attributes,
                          BiomeSpecialEffects effects, BiomeGenerationSettings generationSettings) {
    public static class Builder {
      private final ClimateSettingsBuilder climateSettings;
      private final EnvironmentAttributeMapBuilder attributes;
      private final boolean canModifySpawnSettings;
      private final MobSpawnSettingsBuilder mobSpawnSettings;
      private final BiomeSpecialEffectsBuilder effects;
      private final BiomeGenerationSettingsBuilder generationSettings;
      @Nullable
      private final BiomeModificationContext fabricContext;
      @Nullable
      private final CompatGenerationSettingsBridge fabricGeneration;

      public static Builder copyOf(ResourceKey<Biome> biomeKey, BiomeInfo original) {
        if (original == null) {
          throw new IllegalArgumentException("Biome " + biomeKey + " has no modifiable biome info");
        }
        ClimateSettingsBuilder climateBuilder = ClimateSettingsBuilder.copyOf(original.climateSettings());
        EnvironmentAttributeMapBuilder attributesBuilder = EnvironmentAttributeMapBuilder.copyOf(original.attributes());
        BiomeSpecialEffectsBuilder effectsBuilder = BiomeSpecialEffectsBuilder.copyOf(original.effects());
        BiomeGenerationSettingsBuilder generationBuilder = new BiomeGenerationSettingsBuilder(original.generationSettings());
        return new Builder(biomeKey, climateBuilder, attributesBuilder, effectsBuilder, generationBuilder,
            null, null, null);
      }

      /**
       * 兼容层：基于 Fabric 的生物群系修改上下文创建构建器。
       * 读取实时状态（含此前 Fabric 修改器的改动），{@link #applyToFabric()} 时写回。
       */
      public static Builder wrap(BiomeModificationContext context, Holder<Biome> biomeHolder) {
        Biome biome = biomeHolder.value();

        BiomeModificationContext.WeatherContext weather = context.getWeather();
        ClimateSettingsBuilder climateBuilder = ClimateSettingsBuilder.create(
            weather.hasPrecipitation(), weather.getTemperature(), weather.getTemperatureModifier(), weather.getDownfall());

        EnvironmentAttributeMapBuilder attributesBuilder = EnvironmentAttributeMapBuilder.copyOf(biome.getAttributes());

        BiomeModificationContext.EffectsContext effectsContext = context.getEffects();
        BiomeSpecialEffectsBuilder effectsBuilder = BiomeSpecialEffectsBuilder.create(effectsContext.getWaterColor());
        effectsBuilder.grassColorModifier(effectsContext.getGrassColorModifier());
        effectsBuilder.foliageColorOverride(effectsContext.getFoliageColorOverride());
        effectsBuilder.dryFoliageColorOverride(effectsContext.getDryFoliageColorOverride());
        effectsBuilder.grassColorOverride(effectsContext.getGrassColorOverride());

        BiomeGenerationSettingsBuilder generationBuilder = new BiomeGenerationSettingsBuilder(biome.getGenerationSettings());
        CompatGenerationSettingsBridge generationBridge = (CompatGenerationSettingsBridge) context.getGenerationSettings();

        MobSpawnSettings liveSpawns = readFabricSpawnSettings(context.getMobSpawnSettings());
        // 属性中可能保存着滞后的生成快照，这里换成 Fabric 上下文里的实时数据并保留原修饰器
        EnvironmentAttributeMap.Entry<MobSpawnSettings, ?> spawnEntry =
            attributesBuilder.get(EnvironmentAttributes.NATURAL_MOB_SPAWNS);
        if (spawnEntry != null) {
          if (spawnEntry.modifier() == MobSpawnSettingsModifier.overlay()) {
            attributesBuilder.modify(EnvironmentAttributes.NATURAL_MOB_SPAWNS, MobSpawnSettingsModifier.overlay(), liveSpawns);
          } else {
            attributesBuilder.set(EnvironmentAttributes.NATURAL_MOB_SPAWNS, liveSpawns);
          }
        }

        return new Builder(biomeHolder.unwrapKey().orElse(null), climateBuilder, attributesBuilder, effectsBuilder,
            generationBuilder, context, generationBridge, liveSpawns);
      }

      private Builder(@Nullable ResourceKey<Biome> biomeKey, ClimateSettingsBuilder climateSettings,
                      EnvironmentAttributeMapBuilder attributes, BiomeSpecialEffectsBuilder effects,
                      BiomeGenerationSettingsBuilder generationSettings, @Nullable BiomeModificationContext fabricContext,
                      @Nullable CompatGenerationSettingsBridge fabricGeneration, @Nullable MobSpawnSettings liveSpawns) {
        this.climateSettings = climateSettings;
        this.attributes = attributes;
        this.effects = effects;
        this.generationSettings = generationSettings;
        this.fabricContext = fabricContext;
        this.fabricGeneration = fabricGeneration;

        EnvironmentAttributeMap.Entry<MobSpawnSettings, ?> entry =
            attributes.get(EnvironmentAttributes.NATURAL_MOB_SPAWNS);
        this.canModifySpawnSettings = entry == null || entry.modifier() == MobSpawnSettingsModifier.overlay();
        if (liveSpawns != null) {
          this.mobSpawnSettings = new MobSpawnSettingsBuilder(liveSpawns);
        } else if (entry != null && this.canModifySpawnSettings) {
          this.mobSpawnSettings = new MobSpawnSettingsBuilder((MobSpawnSettings) entry.argument());
        } else {
          this.mobSpawnSettings = new MobSpawnSettingsBuilder(MobSpawnSettings.EMPTY);
        }
      }

      public BiomeInfo build() {
        if (this.canModifySpawnSettings) {
          this.attributes.modify(EnvironmentAttributes.NATURAL_MOB_SPAWNS,
              MobSpawnSettingsModifier.overlay(), this.mobSpawnSettings.build());
        }
        return new BiomeInfo(
            this.climateSettings.build(),
            this.attributes.build(),
            this.effects.build(),
            this.generationSettings.build());
      }

      /** 兼容层：构建并把结果写回 Fabric 的生物群系修改上下文。 */
      public BiomeInfo applyToFabric() {
        BiomeInfo built = this.build();
        if (this.fabricContext == null) {
          return built;
        }

        BiomeModificationContext.WeatherContext weather = this.fabricContext.getWeather();
        weather.setPrecipitation(built.climateSettings().hasPrecipitation());
        weather.setTemperature(built.climateSettings().temperature());
        weather.setTemperatureModifier(built.climateSettings().temperatureModifier());
        weather.setDownfall(built.climateSettings().downfall());

        // 先写属性（包含 NATURAL_MOB_SPAWNS），Fabric 会据此重载它的 spawn 上下文
        this.fabricContext.getAttributes().addAll(built.attributes());

        BiomeModificationContext.EffectsContext effectsContext = this.fabricContext.getEffects();
        effectsContext.setWaterColor(built.effects().waterColor());
        effectsContext.setFoliageColorOverride(built.effects().foliageColorOverride());
        effectsContext.setDryFoliageColorOverride(built.effects().dryFoliageColorOverride());
        effectsContext.setGrassColorOverride(built.effects().grassColorOverride());
        effectsContext.setGrassColorModifier(built.effects().grassColorModifier());

        if (this.fabricGeneration != null) {
          this.generationSettings.applyTo(this.fabricGeneration);
        }
        return built;
      }

      public ClimateSettingsBuilder getClimateSettings() {
        return this.climateSettings;
      }

      public EnvironmentAttributeMapBuilder getAttributes() {
        return this.attributes;
      }

      public BiomeSpecialEffectsBuilder getSpecialEffects() {
        return this.effects;
      }

      public BiomeGenerationSettingsBuilder getGenerationSettings() {
        return this.generationSettings;
      }

      public MobSpawnSettingsBuilder getMobSpawnSettings() {
        return this.mobSpawnSettings;
      }

      private static MobSpawnSettings readFabricSpawnSettings(BiomeModificationContext.MobSpawnSettingsContext spawnContext) {
        Set<MobCategory> defined = spawnContext instanceof CompatSpawnSettingsBridge bridge
            ? bridge.neocompat$getDefinedCategories()
            : spawnContext.getMobCategories();
        MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();
        for (MobCategory category : defined) {
          List<Weighted<MobSpawnSettings.SpawnerData>> mobs = spawnContext.getMobs(category);
          builder.addAllSpawns(category, WeightedList.of(new ArrayList<>(mobs)));
        }
        builder.addAllCosts(spawnContext.getMobCharges());
        return builder.build();
      }
    }
  }
}
