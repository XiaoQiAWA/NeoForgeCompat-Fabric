package cn.neoforged.neoforge.attachment;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * NeoForge 兼容层：关卡附件存档数据。
 *
 * <p>NeoForge 把附件持久化到关卡存档；兼容层通过 SavedData 机制模拟同样行为。
 * 附件的实际读写由 {@code LevelMixin} 的存档钩子完成，
 * 此类仅作为 SavedData 注册占位。</p>
 */
public class LevelAttachmentsSavedData extends SavedData {
    public static final SavedDataType<LevelAttachmentsSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("neoforge", "data_attachments"),
            () -> new LevelAttachmentsSavedData(null),
            LevelAttachmentsSavedData.CODEC,
            DataFixTypes.LEVEL);

    /**
     * NeoForge 兼容层：附件数据编解码器（占位）。
     */
    private static final Codec<LevelAttachmentsSavedData> CODEC = CompoundTag.CODEC.xmap(
            tag -> new LevelAttachmentsSavedData(null),
            data -> new CompoundTag());

    public static void init(ServerLevel level) {
        // Querying the attachment a single time is enough to initialize it,
        // and make sure it gets saved when the level is saved.
        level.getDataStorage().computeIfAbsent(TYPE);
    }

    private final ServerLevel level;

    public LevelAttachmentsSavedData(ServerLevel level) {
        this.level = level;
    }

    @Override
    public boolean isDirty() {
        // Always re-save
        return true;
    }
}
