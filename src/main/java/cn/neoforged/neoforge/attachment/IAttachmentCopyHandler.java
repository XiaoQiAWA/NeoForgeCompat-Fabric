package cn.neoforged.neoforge.attachment;

import net.minecraft.core.HolderLookup;

import javax.annotation.Nullable;

/**
 * Custom copy handler for data attachments, to improve efficiency compared to the default
 * serialize-deserialize-implementation.
 */
public interface IAttachmentCopyHandler<T> {
    /**
     * creates a copy of the attachment. The copy should be equal to serializing and deserializing the attachment.
     *
     * @param attachment the attachment to copy
     * @param holder     the holder the attachment will be part of after copying
     * @return the copy or null if it shouldn't be copied.
     */
    @Nullable
    T copy(T attachment, IAttachmentHolder holder, HolderLookup.Provider provider);
}