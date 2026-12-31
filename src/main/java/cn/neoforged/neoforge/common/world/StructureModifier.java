package cn.neoforged.neoforge.common.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.core.registries.codec.RegistryFileCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import cn.neoforged.neoforge.registries.CustomRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * NeoForge 兼容层：可序列化的结构修改器。
 *
 * <p>结构修改器 JSON 格式：
 * <pre>
 * {
 *   "type": "yourmod:yourserializer",
 *   // 按编解码器附加字段
 * }
 * </pre>
 */
public interface StructureModifier {
    /**
     * 按类型名（{@code neoforge:add_spawns} 等）分发的内联编解码器。
     */
    Codec<StructureModifier> DIRECT_CODEC = Identifier.CODEC.<StructureModifier>dispatch(
        modifier -> {
            Identifier id = idForCodec(modifier.codec());
            if (id == null) {
                throw new IllegalStateException("Unregistered structure modifier type: " + modifier);
            }
            return id;
        },
        id -> {
            MapCodec<? extends StructureModifier> codec = CustomRegistries
                .<MapCodec<? extends StructureModifier>>get(NeoForgeRegistries.Keys.STRUCTURE_MODIFIER_SERIALIZERS, id).orElse(null);
            if (codec == null) {
                throw new IllegalArgumentException("Unknown structure modifier type: " + id);
            }
            return codec;
        });

    /**
     * 按 id 引用结构修改器（用于其他数据包注册表文件）。
     * 仅可与 {@link RegistryOps} 一起使用。
     */
    Codec<Holder<StructureModifier>> REFERENCE_CODEC =
        RegistryFileCodec.create(NeoForgeRegistries.Keys.STRUCTURE_MODIFIERS, DIRECT_CODEC, false);

    /**
     * 按 id、id 列表或标签引用结构修改器。
     * 仅可与 {@link RegistryOps} 一起使用。
     */
    Codec<HolderSet<StructureModifier>> LIST_CODEC =
        RegistryCodecs.holderSet(NeoForgeRegistries.Keys.STRUCTURE_MODIFIERS, DIRECT_CODEC);

    /**
     * 按 id、id 列表或标签引用结构。
     * 仅可与 {@link RegistryOps} 一起使用。
     */
    Codec<HolderSet<Structure>> STRUCTURE_SET_CODEC =
        RegistryCodecs.holderSet(Registries.STRUCTURE);

    /// 通过提供的结构构建器修改信息。
    ///
    /// 允许添加或移除刷怪与世界生成特征，并修改气候与客户端效果。
    ///
    /// @param registries 注册表访问
    /// @param structure  被修改的命名结构（可读取原始数据）
    /// @param phase      结构修改阶段，按枚举常量顺序应用
    void modify(RegistryAccess registries, Holder<Structure> structure, Phase phase, ModifiableStructureInfo.StructureInfo.Builder builder);

    /// {@return 该修改器的编解码器}
    MapCodec<? extends StructureModifier> codec();

    /**
     * 结构修改阶段。
     */
    enum Phase {
        /** 添加阶段。 */
        ADD,
        /** 移除阶段。 */
        REMOVE
    }

    /**
     * 反查编解码器的注册 id。
     */
    static Identifier idForCodec(MapCodec<? extends StructureModifier> codec) {
        for (java.util.Map.Entry<Identifier, MapCodec<? extends StructureModifier>> entry :
            CustomRegistries.<MapCodec<? extends StructureModifier>>values(NeoForgeRegistries.Keys.STRUCTURE_MODIFIER_SERIALIZERS).entrySet()) {
            if (entry.getValue() == codec) {
                return entry.getKey();
            }
        }
        return null;
    }
}
