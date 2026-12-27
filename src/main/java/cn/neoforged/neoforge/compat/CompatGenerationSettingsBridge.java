package cn.neoforged.neoforge.compat;

import java.util.List;

import net.minecraft.core.HolderSet;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 *  兼容层：Fabric 生成设置上下文的内部访问桥。
 *
 * <p>由 {@code FabricGenerationSettingsContextMixin} 实现，用于把 NeoForge 风格的生成设置构建结果
 * 直接写回 Fabric 持有的 {@code BiomeGenerationSettings}。</p>
 */
public interface CompatGenerationSettingsBridge {
  void neocompat$setCarvers(HolderSet<WorldCarver> carvers);

  void neocompat$setFeatures(List<HolderSet<PlacedFeature>> features);

  void neocompat$markFeaturesChanged();
}
