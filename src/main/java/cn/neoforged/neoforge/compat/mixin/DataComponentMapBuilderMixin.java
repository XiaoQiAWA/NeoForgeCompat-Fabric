package cn.neoforged.neoforge.compat.mixin;

import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import cn.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * 兼容层：让 {@code DataComponentMap.Builder} 支持读取已设置的组件，供 {@link ModifyDefaultComponentsEvent} 谓词判断。
 *
 * <p>注意：fabric-api 的 DataComponentMapBuilderMixin 已为同一类实现 {@link DataComponentGetter#get}，
 * 兼容层不再重复覆写该方法（避免 mixin 方法覆盖冲突）。</p>
 */
@Mixin(DataComponentMap.Builder.class)
public abstract class DataComponentMapBuilderMixin implements DataComponentGetter {
  @Shadow
  @Final
  private Reference2ObjectMap<DataComponentType<?>, Object> map;
}
