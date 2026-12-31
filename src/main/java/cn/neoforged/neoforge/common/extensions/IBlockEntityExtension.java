package cn.neoforged.neoforge.common.extensions;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import cn.neoforged.neoforge.attachment.AttachmentType;
import cn.neoforged.neoforge.attachment.IAttachmentHolder;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * 兼容层：注入到 {@link BlockEntity} 的 NeoForge 扩展。
 *
 * <p>Fabric 在渲染时按位置查询方块实体渲染数据，因此这里只需触发方块更新，
 * 让区块重新构建即可达到 NeoForge 的模型数据刷新效果。</p>
 */
public interface IBlockEntityExtension extends IAttachmentHolder {
  /** 方块实体加入世界后调用。 */
  default void onLoad() {
  }

  /**
   * NeoForge 的方块实体附加持久数据。
   *
   * <p>原版把模组自定义数据存进 {@code NeoForgeData} 复合标签，这里由兼容层的
   * Mixin 提供实际存储；未安装运行期实现时返回空标签。</p>
   */
  default net.minecraft.nbt.CompoundTag getPersistentData() {
    return new net.minecraft.nbt.CompoundTag();
  }

  /** 该方块实体提供给模型的数据。 */
  default cn.neoforged.neoforge.model.data.ModelData getModelData() {
    return cn.neoforged.neoforge.model.data.ModelData.EMPTY;
  }

  /** 请求刷新该方块实体的模型数据。 */
  default void requestModelDataUpdate() {
    BlockEntity self = (BlockEntity) this;
    Level level = self.getLevel();
    if (level != null && level.isClientSide()) {
      level.setBlocksDirty(self.getBlockPos(), self.getBlockState(), self.getBlockState());
    }
  }

  //
  // IAttachmentHolder default-method bridge: mixin 实现实际存储。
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
    return previous;
  }

  @Override
  default <T> @Nullable T removeData(AttachmentType<T> type) {
    return removeAttachment(type);
  }

  /** 返回方块实体全部附件的映射（只读视图，mixin 覆盖以提供真实存储）。 */
  default Map<AttachmentType<?>, Object> attachmentMap() {
    return Map.of();
  }

  /** mixin 挂钩：写入附件。 */
  default boolean putAttachment(AttachmentType<?> type, Object value) {
    return false;
  }

  /** mixin 挂钩：移除附件并返回旧值。 */
  @Nullable
  default <T> T removeAttachment(AttachmentType<T> type) {
    return null;
  }
}