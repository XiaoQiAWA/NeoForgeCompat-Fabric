package cn.neoforged.neoforge.server.permission.nodes;

import java.util.function.Function;

/**
 * 用于构造 {@link PermissionDynamicContext} 的键。
 *
 * <p>键与其值一起为权限处理器提供额外上下文，例如用维度上下文键约束建筑权限。</p>
 */
public record PermissionDynamicContextKey<T>(Class<T> typeToken, String name, Function<T, String> serializer) {
    public PermissionDynamicContext<T> createContext(T value) {
        return new PermissionDynamicContext<>(this, value);
    }
}