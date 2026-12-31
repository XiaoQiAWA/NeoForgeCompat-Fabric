package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.TypedInstance;
import cn.neoforged.neoforge.registries.datamaps.DataMapType;
import cn.neoforged.neoforge.registries.datamaps.IWithData;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：TypedInstance 数据地图访问。
 *
 * <p>NeoForge 把 DataMap 查询挂在原版 Holder 上；原版 26.4 无此机制，
 * 兼容层返回 {@code null}（表示无数据）。</p>
 */
public interface TypedInstanceExtension<T> extends IWithData<T> {
    @Nullable
    @Override
    default <D> D getData(DataMapType<T, D> type) {
        // 兼容层：原版 Holder 无 DataMap 查询
        return null;
    }

    private TypedInstance<T> self() {
        return (TypedInstance<T>) this;
    }
}
