package cn.neoforged.neoforge.compat;

import java.util.Set;

import net.minecraft.world.entity.MobCategory;

/**
 *  兼容层：Fabric 生物生成上下文的内部访问桥。
 *
 * <p>Fabric 的公开接口不暴露已经声明但内容为空的生成分类，这里通过 mixin 读取内部集合。</p>
 */
public interface CompatSpawnSettingsBridge {
  Set<MobCategory> neocompat$getDefinedCategories();
}
