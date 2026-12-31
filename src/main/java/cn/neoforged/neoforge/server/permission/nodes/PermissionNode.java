package cn.neoforged.neoforge.server.permission.nodes;

import com.google.common.base.Preconditions;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import cn.neoforged.neoforge.server.permission.PermissionAPI;
import org.jetbrains.annotations.Nullable;

/**
 * 权限系统的基本单元。
 *
 * <p>节点由点分字符串 nodeName 唯一标识，推荐结构为 {@code modid.name}；API 不要求隐式层级。
 * 每个节点带有一个 {@link PermissionType} 与一个默认 {@link PermissionResolver}，
 * 还可绑定若干 {@link PermissionDynamicContextKey}。</p>
 *
 * <p>节点应通过 {@code PermissionGatherEvent.Nodes} 注册并静态保存在字段中，
 * 之后每次查询复用同一实例：{@link PermissionAPI#getPermission}。</p>
 */
public final class PermissionNode<T> {
    private final String nodeName;
    private final PermissionType<T> type;
    private final PermissionResolver<T> defaultResolver;
    private final PermissionDynamicContextKey<?>[] dynamics;

    @Nullable
    private Component readableName;
    @Nullable
    private Component description;

    /** 以 "namespace.path" 作为节点名的便捷构造。 */
    public PermissionNode(Identifier nodeName, PermissionType<T> type, PermissionResolver<T> defaultResolver, PermissionDynamicContextKey... dynamics) {
        this(nodeName.getNamespace(), nodeName.getPath(), type, defaultResolver, dynamics);
    }

    /** 以 "modid.nodename" 作为节点名的便捷构造。 */
    public PermissionNode(String modID, String nodeName, PermissionType<T> type, PermissionResolver<T> defaultResolver, PermissionDynamicContextKey... dynamics) {
        this(modID + "." + nodeName, type, defaultResolver, dynamics);
    }

    /**
     * @param nodeName        节点标识，推荐结构 "modid.path.for.node"
     * @param type            权限类型，只用 {@link PermissionTypes} 中的类型
     * @param defaultResolver 默认解析器，权限处理器可以选用
     * @param dynamics        动态上下文键；想使用就必须传入构造器
     */
    private PermissionNode(String nodeName, PermissionType<T> type, PermissionResolver<T> defaultResolver, PermissionDynamicContextKey... dynamics) {
        this.nodeName = nodeName;
        this.type = type;
        this.dynamics = dynamics;
        this.defaultResolver = defaultResolver;
    }

    /**
     * 设置人类可读的名称与描述。
     *
     * <p>使用可翻译组件时，名称键格式 {@code "permission.name.<nodename>"}，描述键格式 {@code "permission.desc.<nodename>"}。
     * 需要分别放在服务端 data 与客户端 assets 的语言文件里。</p>
     */
    public PermissionNode setInformation(Component readableName, Component description) {
        Preconditions.checkNotNull(readableName, "Readable name for PermissionNodes must not be null %s", this.nodeName);
        Preconditions.checkNotNull(description, "Description for PermissionNodes must not be null %s", this.nodeName);

        this.readableName = readableName;
        this.description = description;

        return this;
    }

    public String getNodeName() {
        return nodeName;
    }

    public PermissionType<T> getType() {
        return type;
    }

    public PermissionDynamicContextKey<?>[] getDynamics() {
        return dynamics;
    }

    public PermissionResolver<T> getDefaultResolver() {
        return defaultResolver;
    }

    @Nullable
    public Component getReadableName() {
        return readableName;
    }

    @Nullable
    public Component getDescription() {
        return description;
    }

    /** 解析节点默认值的函数接口。 */
    @FunctionalInterface
    public interface PermissionResolver<T> {
        /**
         * @param player     在线玩家；为 null 时 playerUUID 表示离线玩家
         * @param playerUUID 玩家 UUID（player 非空时必须与其一致）
         * @param context    提供的动态上下文
         * @return 对应的权限值
         */
        T resolve(@Nullable ServerPlayer player, UUID playerUUID, PermissionDynamicContext<?>... context);
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof PermissionNode otherNode)) return false;
        return nodeName.equals(otherNode.nodeName) && type.equals(otherNode.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nodeName, type);
    }
}