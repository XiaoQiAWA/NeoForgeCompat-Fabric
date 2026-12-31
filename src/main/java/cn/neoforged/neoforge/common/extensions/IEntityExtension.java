package cn.neoforged.neoforge.common.extensions;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.entity.item.ItemEntity;
import cn.neoforged.neoforge.attachment.AttachmentType;
import cn.neoforged.neoforge.attachment.IAttachmentHolder;
import cn.neoforged.neoforge.attachment.IAttachmentSerializer;
import cn.neoforged.neoforge.capabilities.EntityCapability;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Map;

/** 兼容层：注入到 {@link Entity} 的 NeoForge 扩展。 */
public interface IEntityExtension extends IAttachmentHolder {
  /** 实体的流体交互状态。 */
  default EntityFluidInteraction getFluidInteraction() {
    return ((Entity) this).fluidInteraction;
  }

  /** 当前正在收集掉落物时返回该集合，否则为 {@code null}。 */
  @Nullable
  default Collection<ItemEntity> captureDrops() {
    return null;
  }

  /** 开始或结束掉落收集，返回上一次的收集集合。 */
  @Nullable
  default Collection<ItemEntity> captureDrops(@Nullable Collection<ItemEntity> value) {
    return null;
  }

  /** NeoForge：从另一个实体复制附件，{@code isDeath} 时只复制标记了死亡复制的附件。 */
  default void copyAttachmentsFrom(Entity from, boolean isDeath) {
    cn.neoforged.neoforge.attachment.AttachmentInternals.copyEntityAttachments(from, (Entity) this, isDeath);
  }

  //
  // IAttachmentHolder default-method bridge: mixin 实现实际存储，这里保持接口对齐 NeoForge。
  //

  @Override
  default boolean hasAttachments() {
    return !attachmentMap().isEmpty();
  }

  @Override
  default boolean hasData(AttachmentType<?> type) {
    return attachmentMap().containsKey(type);
  }

  @Override
  default <T> T getData(AttachmentType<T> type) {
    T existing = getExistingDataOrNull(type);
    if (existing == null) {
      existing = type.create(this);
      putAttachment(type, existing);
    }
    return existing;
  }

  @Override
  @Nullable
  default <T> T getExistingDataOrNull(AttachmentType<T> type) {
    return (T) attachmentMap().get(type);
  }

  @Override
  default <T> @Nullable T setData(AttachmentType<T> type, T data) {
    T previous = getExistingDataOrNull(type);
    putAttachment(type, data);
    syncData(type);
    return previous;
  }

  @Override
  default <T> @Nullable T removeData(AttachmentType<T> type) {
    return removeAttachment(type);
  }

  /** 返回实体全部附件的映射（只读视图，mixin 覆盖以提供真实存储）。 */
  default Map<AttachmentType<?>, Object> attachmentMap() {
    return Map.of();
  }

  /** mixin 挂钩：写入附件并返回是否新增。 */
  default boolean putAttachment(AttachmentType<?> type, Object value) {
    return false;
  }

  /** mixin 挂钩：移除附件并返回旧值。 */
  @Nullable
  default <T> T removeAttachment(AttachmentType<T> type) {
    return null;
  }

  /** mixin 挂钩：触发附件网络同步。 */
  @Override
  default void syncData(AttachmentType<?> type) {
  }

  /** 查询实体能力。 */
  @Nullable
  default <T, C> T getCapability(EntityCapability<T, C> capability, C context) {
    return capability.getCapability((Entity) this, context);
  }

  /** 查询无上下文实体能力。 */
  @Nullable
  default <T> T getCapability(EntityCapability<T, Void> capability) {
    return capability.getCapability((Entity) this, null);
  }
}