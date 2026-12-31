package cn.neoforged.neoforge.attachment;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import cn.neoforged.neoforge.common.extensions.IEntityExtension;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * NeoForge 兼容层内部工具：注册表查询与附件复制桥接。
 */
public final class AttachmentInternals {
    private AttachmentInternals() {}

    /** 查询附件类型的注册表 ID，未注册时返回 {@code null}。 */
    @Nullable
    public static Identifier getKey(AttachmentType<?> type) {
        return cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge.getAttachmentTypeId(type);
    }

    /** 按注册表 ID 查询附件类型，未注册时返回 {@code null}。 */
    @Nullable
    public static AttachmentType<?> getType(Identifier id) {
        return cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge.getAttachmentType(id);
    }

    /**
     * Copy some attachments to another holder.
     */
    private static <H extends IAttachmentHolder> void copyAttachments(HolderLookup.Provider provider, H from, H to, Predicate<AttachmentType<?>> filter) {
        // 兼容层：IAttachmentHolder 无 attachments 字段；用公共 API 遍历
        // 注意：IAttachmentHolder 不提供枚举所有附件类型的方法，
        // 因此这里只复制已知的可序列化附件类型
        for (var entry : cn.neoforged.neoforge.registries.CustomRegistries.<AttachmentType<?>>values(
                cn.neoforged.neoforge.registries.NeoForgeRegistries.Keys.ATTACHMENT_TYPES).entrySet()) {
            AttachmentType<?> type = entry.getValue();
            if (type.serializer == null || !filter.test(type)) {
                continue;
            }
            Optional<?> data = from.getExistingData(type);
            if (data.isEmpty()) {
                continue;
            }
            @SuppressWarnings("unchecked")
            var copyHandler = (IAttachmentCopyHandler<Object>) type.copyHandler;
            Object copy = copyHandler.copy(data.get(), to, provider);
            if (copy != null) {
                to.setData((AttachmentType<Object>) type, copy);
            }
        }
    }

    /**
     * 兼容层内部：把附件值复制到新 holder（供 mixin 与 {@code AsField} 使用）。
     */
    @Nullable
    @SuppressWarnings("unchecked")
    public static <T> T copyValue(AttachmentType<T> type, T value, IAttachmentHolder target, HolderLookup.Provider provider) {
        return ((IAttachmentCopyHandler<T>) type.copyHandler).copy(value, target, provider);
    }

    public static void copyChunkAttachmentsOnPromotion(HolderLookup.Provider provider, AttachmentHolder.AsField from, AttachmentHolder.AsField to) {
        copyAttachments(provider, from, to, type -> true);
    }

    /**
     * Do not call directly, use {@link IEntityExtension#copyAttachmentsFrom(Entity, boolean)}.
     */
    public static void copyEntityAttachments(Entity from, Entity to, boolean isDeath) {
        // 兼容层：Entity 通过 IEntityExtension 注入 IAttachmentHolder
        if (from instanceof IEntityExtension fromExt && to instanceof IEntityExtension toExt) {
            copyAttachments(from.registryAccess(), fromExt, toExt, isDeath ? type -> type.copyOnDeath : type -> true);
        }
    }

    /// Serializes attachments that have no sync handler; used for client-local session data.
    public static void serializeNonSyncedAttachments(AttachmentHolder holder, ValueOutput output) {
        holder.serializeAttachments(output, type -> type.syncHandler == null);
    }

    /// Counterpart of [#serializeNonSyncedAttachments]; synced types in the input are ignored.
    public static void deserializeNonSyncedAttachments(AttachmentHolder holder, ValueInput input) {
        holder.deserializeAttachments(input, type -> type.syncHandler == null);
    }
}