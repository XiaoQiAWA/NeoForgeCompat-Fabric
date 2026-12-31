package cn.neoforged.neoforge.network.payload;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import cn.neoforged.neoforge.attachment.AttachmentSyncHandler;
import cn.neoforged.neoforge.attachment.AttachmentType;
import cn.neoforged.neoforge.common.NeoForgeMod;
import cn.neoforged.neoforge.registries.CustomRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * NeoForge 兼容层：附件同步载荷。
 *
 * <p>服务端把附件变化发给跟踪该实体的客户端。</p>
 */
public record SyncAttachmentPayload(Identifier typeId, int entityId, boolean removal, @javax.annotation.Nullable Object value)
    implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<SyncAttachmentPayload> TYPE =
      new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(NeoForgeMod.MOD_ID, "sync_attachment"));

  public static final StreamCodec<RegistryFriendlyByteBuf, SyncAttachmentPayload> STREAM_CODEC =
      StreamCodec.of(SyncAttachmentPayload::encode, SyncAttachmentPayload::decode);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void encode(RegistryFriendlyByteBuf buffer, SyncAttachmentPayload payload) {
    buffer.writeIdentifier(payload.typeId);
    buffer.writeVarInt(payload.entityId);
    buffer.writeBoolean(payload.removal);
    if (!payload.removal) {
      AttachmentType<?> type = lookup(payload.typeId);
      AttachmentSyncHandler handler = type == null ? null : type.syncHandler();
      if (handler == null) {
        throw new IllegalStateException("Missing sync handler for attachment " + payload.typeId);
      }
      handler.write(buffer, payload.value, false);
    }
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static SyncAttachmentPayload decode(RegistryFriendlyByteBuf buffer) {
    Identifier typeId = buffer.readIdentifier();
    int entityId = buffer.readVarInt();
    boolean removal = buffer.readBoolean();
    Object value = null;
    if (!removal) {
      AttachmentType<?> type = lookup(typeId);
      AttachmentSyncHandler handler = type == null ? null : type.syncHandler();
      if (handler == null) {
        throw new IllegalStateException("Missing sync handler for attachment " + typeId);
      }
      value = handler.read(null, buffer, null);
    }
    return new SyncAttachmentPayload(typeId, entityId, removal, value);
  }

  private static AttachmentType<?> lookup(Identifier id) {
    return CustomRegistries.values(NeoForgeRegistries.Keys.ATTACHMENT_TYPES).get(id);
  }
}
