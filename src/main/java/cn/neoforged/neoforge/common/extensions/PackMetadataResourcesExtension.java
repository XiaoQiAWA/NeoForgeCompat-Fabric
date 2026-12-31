package cn.neoforged.neoforge.common.extensions;

public interface PackMetadataResourcesExtension {
    /// {@return {@code true} if the pack should be hidden from any user interfaces}
    default boolean isHidden() {
        return false;
    }
}
