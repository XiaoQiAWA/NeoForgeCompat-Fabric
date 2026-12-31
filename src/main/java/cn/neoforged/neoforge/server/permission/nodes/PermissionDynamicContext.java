package cn.neoforged.neoforge.server.permission.nodes;

import java.util.Objects;
import org.jetbrains.annotations.Nullable;

/** PermissionDynamicContextKey 与对应类型值的组合；用 {@link PermissionDynamicContextKey#createContext(Object)} 构造。 */
public final class PermissionDynamicContext<T> {
    private PermissionDynamicContextKey<T> dynamic;
    private T value;

    PermissionDynamicContext(PermissionDynamicContextKey<T> dynamic, T value) {
        this.dynamic = dynamic;
        this.value = value;
    }

    public PermissionDynamicContextKey<T> getDynamic() {
        return dynamic;
    }

    public T getValue() {
        return value;
    }

    public String getSerializedValue() {
        return this.dynamic.serializer().apply(this.value);
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof PermissionDynamicContext otherContext)) return false;
        return dynamic.equals(otherContext.dynamic) && value.equals(otherContext.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dynamic, value);
    }
}