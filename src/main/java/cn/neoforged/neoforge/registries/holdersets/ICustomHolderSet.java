package cn.neoforged.neoforge.registries.holdersets;

import net.minecraft.core.HolderSet;

/**
 * Interface for mods' custom holderset types
 */
public interface ICustomHolderSet<T> extends HolderSet<T> {
    /**
     * {@return HolderSetType registered to {@link ForgeRegistries.HOLDER_SET_TYPES}}
     */
    HolderSetType type();

    /**
     * NeoForge 兼容层：该自定义 HolderSet 的序列化类型（原版 HolderSet 无此方法）。
     */
    default SerializationType serializationType() {
        return SerializationType.OBJECT;
    }
}
