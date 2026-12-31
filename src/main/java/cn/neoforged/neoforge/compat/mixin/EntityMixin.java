package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import cn.neoforged.neoforge.attachment.AttachmentInternals;
import cn.neoforged.neoforge.attachment.AttachmentSync;
import cn.neoforged.neoforge.attachment.AttachmentType;
import cn.neoforged.neoforge.common.extensions.IEntityExtension;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;

/** 运行期把 NeoForge 的实体扩展接口挂到原版实体上，并实现掉落捕获与附件存储。 */
@Mixin(Entity.class)
public abstract class EntityMixin implements IEntityExtension {
  @Unique
  private static final Logger neocompat$LOGGER = LogManager.getLogger("NeoForgeCompat/Attachments");
  /** NeoForge 中“当前正在收集的掉落物”集合，用于 LivingDropsEvent 拦截。 */
  @Unique
  @Nullable
  private Collection<ItemEntity> neocompat$captureDrops = null;

  /** NeoForge 附件数据，按附件类型区分。 */
  @Unique
  @Nullable
  private Map<AttachmentType<?>, Object> neocompat$attachments = null;

  @Override
  @Nullable
  public Collection<ItemEntity> captureDrops() {
    return neocompat$captureDrops;
  }

  @Override
  @Nullable
  public Collection<ItemEntity> captureDrops(@Nullable Collection<ItemEntity> value) {
    Collection<ItemEntity> previous = neocompat$captureDrops;
    neocompat$captureDrops = value;
    return previous;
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

  @Override
  public void syncData(AttachmentType<?> type) {
    if (type.syncHandler() == null) {
      return;
    }
    Entity self = (Entity) (Object) this;
    if (self.level() == null || self.level().isClientSide()) {
      return;
    }
    AttachmentSync.syncEntityUpdate(self, type);
  }

  /** 存档时把可序列化附件写入实体 NBT（NeoForge 的 neoforge:attachments 键）。 */
  @Inject(method = "saveWithoutId", at = @At("TAIL"))
  private void neocompat$saveAttachments(net.minecraft.world.level.storage.ValueOutput output, CallbackInfo ci) {
    if (neocompat$attachments == null || neocompat$attachments.isEmpty()) {
      return;
    }
    var child = output.child("neoforge:attachments");
    for (Map.Entry<AttachmentType<?>, Object> entry : neocompat$attachments.entrySet()) {
      AttachmentType<?> type = entry.getKey();
      if (type.serializer() == null) {
        continue;
      }
      net.minecraft.resources.Identifier id = NeoForgeRegistrationBridge.getAttachmentTypeId(type);
      if (id == null) {
        continue;
      }
      try {
        var serialized = child.child(id.toString());
        if (!((cn.neoforged.neoforge.attachment.IAttachmentSerializer) type.serializer()).write(entry.getValue(), serialized)) {
          child.discard(id.toString());
        }
      } catch (Exception exception) {
        neocompat$LOGGER.error("Failed to serialize data attachment {}. Skipping.", id, exception);
      }
    }
  }

  /** 读档时按注册表里的附件类型恢复。 */
  @Inject(method = "load", at = @At("TAIL"))
  private void neocompat$loadAttachments(net.minecraft.world.level.storage.ValueInput input, CallbackInfo ci) {
    input.child("neoforge:attachments").ifPresent(child -> {
      for (var key : child.keySet()) {
        net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.tryParse(key);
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

  /** 复制实体附件（死亡/转换时由 AttachmentInternals 调用）。 */
  @Unique
  @SuppressWarnings("unchecked")
  public void neocompat$copyAttachmentsFrom(Entity from, boolean isDeath) {
    Map<AttachmentType<?>, Object> source = ((IEntityExtension) from).attachmentMap();
    if (source.isEmpty()) {
      return;
    }
    for (Map.Entry<AttachmentType<?>, Object> entry : source.entrySet()) {
      AttachmentType<?> type = entry.getKey();
      if (isDeath && !type.copyOnDeath()) {
        continue;
      }
      Object copy = AttachmentInternals.copyValue((AttachmentType<Object>) type, (Object) entry.getValue(), this, from.registryAccess());
      if (copy != null) {
        neocompat$attachmentMap().put(type, copy);
      }
    }
  }

  /** 当处于收集状态时，把生成的掉落物拦截到集合里而不是直接丢进世界。 */
  @Redirect(
      method = "spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/entity/item/ItemEntity;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
  private boolean neocompat$captureSpawnAtLocation(ServerLevel level, Entity entity) {
    if (neocompat$captureDrops != null) {
      neocompat$captureDrops.add((ItemEntity) entity);
      return true;
    }
    return level.addFreshEntity(entity);
  }

  /**  实体构造完成时广播 {@code EntityEvent.EntityConstructing}。 */
  @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V", at = @At("RETURN"))
  private void neocompat$entityConstructing(CallbackInfo ci) {
    cn.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
        new cn.neoforged.neoforge.event.entity.EntityEvent.EntityConstructing((Entity) (Object) this));
  }
}