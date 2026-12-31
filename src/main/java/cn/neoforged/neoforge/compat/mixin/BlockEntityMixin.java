package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity;
import cn.neoforged.neoforge.attachment.AttachmentType;
import cn.neoforged.neoforge.attachment.IAttachmentSerializer;
import cn.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.Map;

/** 运行期把 NeoForge 的方块实体扩展接口挂到原版方块实体上，并实现附件存储与持久化。 */
@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin implements IBlockEntityExtension, RenderDataBlockEntity {
  @Unique
  private static final Logger neocompat$LOGGER = LogManager.getLogger("NeoForgeCompat/Attachments");

  /**
   * 把 NeoForge 的 {@code getModelData} 暴露给 Fabric 的渲染数据查询。
   */
  @Override
  public Object getRenderData() {
    return getModelData();
  }

  @Unique
  @Nullable
  private Map<AttachmentType<?>, Object> neocompat$attachments = null;

  /** NeoForge 的附加持久数据，随方块实体存档读写。 */
  @Unique
  private final net.minecraft.nbt.CompoundTag neocompat$persistentData = new net.minecraft.nbt.CompoundTag();

  @Override
  public net.minecraft.nbt.CompoundTag getPersistentData() {
    return neocompat$persistentData;
  }

  @Inject(method = "saveCustomOnly(Lnet/minecraft/world/level/storage/ValueOutput;)V", at = @At("TAIL"))
  private void neocompat$savePersistentData(ValueOutput output, CallbackInfo ci) {
    if (!neocompat$persistentData.isEmpty()) {
      output.store("NeoForgeData", net.minecraft.nbt.CompoundTag.CODEC, neocompat$persistentData);
    }
  }

  @Inject(method = "loadCustomOnly(Lnet/minecraft/world/level/storage/ValueInput;)V", at = @At("TAIL"))
  private void neocompat$loadPersistentData(ValueInput input, CallbackInfo ci) {
    input.read("NeoForgeData", net.minecraft.nbt.CompoundTag.CODEC).ifPresent(tag -> neocompat$persistentData.merge(tag));
  }

  @Unique
  private Map<AttachmentType<?>, Object> neocompat$attachmentMap() {
    if (neocompat$attachments == null) {
      neocompat$attachments = new IdentityHashMap<>();
    }
    return neocompat$attachments;
  }

  @Override
  public Map<AttachmentType<?>, Object> attachmentMap() {
    return neocompat$attachments == null ? Map.of() : neocompat$attachments;
  }

  @Override
  public boolean putAttachment(AttachmentType<?> type, Object value) {
    if (value == null) {
      return neocompat$attachments != null && neocompat$attachments.remove(type) != null;
    }
    return neocompat$attachmentMap().put(type, value) == null;
  }

  @Override
  @Nullable
  @SuppressWarnings("unchecked")
  public <T> T removeAttachment(AttachmentType<T> type) {
    if (neocompat$attachments == null) {
      return null;
    }
    return (T) neocompat$attachments.remove(type);
  }

  /** 存档时把可序列化附件写入方块实体 NBT（NeoForge 的 neoforge:attachments 键）。 */
  @Inject(method = "saveCustomOnly(Lnet/minecraft/world/level/storage/ValueOutput;)V", at = @At("TAIL"))
  private void neocompat$saveAttachments(ValueOutput output, CallbackInfo ci) {
    if (neocompat$attachments == null || neocompat$attachments.isEmpty()) {
      return;
    }
    var child = output.child("neoforge:attachments");
    for (Map.Entry<AttachmentType<?>, Object> entry : neocompat$attachments.entrySet()) {
      AttachmentType<?> type = entry.getKey();
      if (type.serializer() == null) {
        continue;
      }
      Identifier id = NeoForgeRegistrationBridge.getAttachmentTypeId(type);
      if (id == null) {
        continue;
      }
      try {
        var serialized = child.child(id.toString());
        if (!((IAttachmentSerializer) type.serializer()).write(entry.getValue(), serialized)) {
          child.discard(id.toString());
        }
      } catch (Exception exception) {
        neocompat$LOGGER.error("Failed to serialize data attachment {}. Skipping.", id, exception);
      }
    }
  }

  /** 读档时按注册表里的附件类型恢复。 */
  @Inject(method = "loadCustomOnly(Lnet/minecraft/world/level/storage/ValueInput;)V", at = @At("TAIL"))
  private void neocompat$loadAttachments(ValueInput input, CallbackInfo ci) {
    input.child("neoforge:attachments").ifPresent(child -> {
      for (var key : child.keySet()) {
        Identifier id = Identifier.tryParse(key);
        if (id == null) {
          continue;
        }
        AttachmentType<?> type = NeoForgeRegistrationBridge.getAttachmentType(id);
        if (type == null || type.serializer() == null) {
          continue;
        }
        try {
          Object value = type.serializer().read(this, child.childOrEmpty(key));
          neocompat$attachmentMap().put(type, value);
        } catch (Exception exception) {
          neocompat$LOGGER.error("Failed to deserialize data attachment {}. Skipping.", id, exception);
        }
      }
    });
  }
}
