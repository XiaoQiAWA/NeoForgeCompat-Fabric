package cn.neoforged.neoforge.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import javax.annotation.Nullable;

/// Session Data for a server. Saves through MinecraftServer#getDataStorage().
public final class ServerSessionData extends SessionData {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("neoforge", "session_attachments");

    private final MinecraftServer server;
    private final SavedDataType<Storage> savedDataType;

    public ServerSessionData(MinecraftServer server) {
        this.server = server;
        Codec<Storage> codec = makeCodec();
        this.savedDataType = new SavedDataType<>(ID, Storage::new, codec, net.minecraft.util.datafix.DataFixTypes.LEVEL);
    }

    /// Creates the holder and loads it from the server's data storage, which then keeps it registered for saving.
    public static ServerSessionData create(MinecraftServer server) {
        var data = new ServerSessionData(server);
        server.getDataStorage().computeIfAbsent(data.savedDataType);
        return data;
    }

    public SavedDataType<? extends SavedData> savedDataType() {
        return savedDataType;
    }

    private Codec<Storage> makeCodec() {
        return CompoundTag.CODEC.flatXmap(tag -> {
            ProblemReporter.Collector reporter = new ProblemReporter.Collector();
            // Note: Side effect here, keep an eye on this
            deserializeAttachments(TagValueInput.create(reporter, server.registryAccess(), tag));
            return reporter.hasAnyProblems()
                    ? DataResult.error(() -> "Deserialisation error in session attachments: " + reporter.getReport())
                    : DataResult.success(new Storage());
        }, storage -> {
            ProblemReporter.Collector reporter = new ProblemReporter.Collector();
            var tag = TagValueOutput.createWithContext(reporter, server.registryAccess());
            serializeAttachments(tag);
            return reporter.hasAnyProblems()
                    ? DataResult.error(() -> "Serialisation error in session attachments: " + reporter.getReport())
                    : DataResult.success(tag.buildResult());
        });
    }

    @Override
    public void syncData(AttachmentType<?> type) {
        AttachmentSync.syncSessionUpdate(server, this, type);
    }

    // Marker: the data lives in the enclosing holder
    private static final class Storage extends SavedData {
        @Override
        public boolean isDirty() {
            // Always re-save
            return true;
        }
    }
}