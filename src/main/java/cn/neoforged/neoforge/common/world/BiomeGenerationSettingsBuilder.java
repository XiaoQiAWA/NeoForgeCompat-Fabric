package cn.neoforged.neoforge.common.world;

import java.util.ArrayList;
import java.util.List;

import cn.neoforged.neoforge.compat.CompatGenerationSettingsBridge;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 *  NeoForge 兼容层：生物群系生成设置构建器。
 */
public class BiomeGenerationSettingsBuilder extends BiomeGenerationSettings.PlainBuilder {
  public BiomeGenerationSettingsBuilder(BiomeGenerationSettings orig) {
    orig.getCarvers().forEach(this.getCarvers()::add);
    orig.features().forEach(holders -> {
      List<Holder<PlacedFeature>> list = new ArrayList<>();
      holders.forEach(list::add);
      this.features.add(list);
    });
  }

  public List<Holder<PlacedFeature>> getFeatures(GenerationStep.Decoration stage) {
    this.addFeatureStepsUpTo(stage.ordinal());
    return this.features.get(stage.ordinal());
  }

  public List<Holder<WorldCarver>> getCarvers() {
    return this.carvers;
  }

  /** 兼容层内部：把构建结果写回 Fabric 生成设置上下文持有的 {@code BiomeGenerationSettings}。 */
  public void applyTo(CompatGenerationSettingsBridge bridge) {
    bridge.neocompat$setCarvers(HolderSet.direct(new ArrayList<>(this.carvers)));
    List<HolderSet<PlacedFeature>> featureSets = new ArrayList<>(this.features.size());
    for (List<Holder<PlacedFeature>> step : this.features) {
      featureSets.add(HolderSet.direct(new ArrayList<>(step)));
    }
    bridge.neocompat$setFeatures(featureSets);
    bridge.neocompat$markFeaturesChanged();
  }
}
