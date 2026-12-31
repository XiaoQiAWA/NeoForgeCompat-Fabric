package cn.neoforged.neoforge.server.permission.handler;

import java.util.Set;
import java.util.UUID;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import cn.neoforged.neoforge.server.permission.PermissionAPI;
import cn.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext;
import cn.neoforged.neoforge.server.permission.nodes.PermissionNode;

/**
 * 权限 API 的核心：管理 {@link PermissionNode} 并处理所有权限查询。
 *
 * <p>查询权限不需要自己实现 PermissionHandler；可以通过 {@code PermissionGatherEvent.Handler} 事件注册自己的实现。</p>
 */
public interface IPermissionHandler {
    /** {@return 权限处理器的标识} */
    Identifier getIdentifier();

    /** {@return 已注册权限节点的不可变视图} */
    Set<PermissionNode<?>> getRegisteredNodes();

    /**
     * 模组必须通过 {@link PermissionAPI#getPermission} 查询。
     * 节点必须先用 {@code PermissionGatherEvent.Nodes} 事件注册。
     */
    <T> T getPermission(ServerPlayer player, PermissionNode<T> node, PermissionDynamicContext<?>... context);

    /** 见 {@link #getPermission(ServerPlayer, PermissionNode, PermissionDynamicContext[])}，作用于离线玩家。 */
    <T> T getOfflinePermission(UUID player, PermissionNode<T> node, PermissionDynamicContext<?>... context);
}