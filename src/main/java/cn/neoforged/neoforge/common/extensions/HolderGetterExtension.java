package cn.neoforged.neoforge.common.extensions;

import java.util.Optional;
import cn.neoforged.neoforge.registries.holdersets.AnyHolderSet;

public interface HolderGetterExtension<T> {
    /// {@return the instance of the HolderSet representing all values of this getter}
    default Optional<AnyHolderSet<T>> getCompleteHolderSet() {
        return AnyHolderSet.unbound();
    }

    /// {@return the instance of the HolderSet representing all values of this getter, or throws}
    default AnyHolderSet<T> getCompleteHolderSetOrThrow() {
        return this.getCompleteHolderSet().orElseThrow(() -> new IllegalStateException("The complete HolderSet (AnyHolderSet) is missing"));
    }
}
