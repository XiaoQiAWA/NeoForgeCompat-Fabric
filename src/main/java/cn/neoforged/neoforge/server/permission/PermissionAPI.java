package cn.neoforged.neoforge.server.permission;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.common.config.NeoForgeSyncedConfig;
import cn.neoforged.neoforge.server.ServerLifecycleHooks;
import cn.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import cn.neoforged.neoforge.server.permission.exceptions.UnregisteredPermissionException;
import cn.neoforged.neoforge.server.permission.handler.DefaultPermissionHandler;
import cn.neoforged.neoforge.server.permission.handler.IPermissionHandler;
import cn.neoforged.neoforge.server.permission.handler.IPermissionHandlerFactory;
import cn.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext;
import cn.neoforged.neoforge.server.permission.nodes.PermissionNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

public final class PermissionAPI {
    private static final Logger LOGGER = LogManager.getLogger();
    private static IPermissionHandler activeHandler = null;

    public static Collection<PermissionNode<?>> getRegisteredNodes() {
        return activeHandler == null ? Collections.emptySet() : activeHandler.getRegisteredNodes();
    }

    private PermissionAPI() {}

    /** @return 当前活动权限处理器的 Identifier */
    @Nullable
    public static Identifier getActivePermissionHandler() {
        return activeHandler == null ? null : activeHandler.getIdentifier();
    }

    /**
     * 查询玩家在给定节点与上下文下的权限。
     * 节点必须先用 {@link PermissionGatherEvent.Nodes} 注册，否则抛 {@link UnregisteredPermissionException}。
     */
    public static <T> T getPermission(ServerPlayer player, PermissionNode<T> node, PermissionDynamicContext<?>... context) {
        if (!activeHandler.getRegisteredNodes().contains(node)) throw new UnregisteredPermissionException(node);
        return activeHandler.getPermission(player, node, context);
    }

    /** 见 {@link #getPermission(ServerPlayer, PermissionNode, PermissionDynamicContext[])}，作用于离线玩家。 */
    public static <T> T getOfflinePermission(UUID player, PermissionNode<T> node, PermissionDynamicContext<?>... context) {
        if (!activeHandler.getRegisteredNodes().contains(node)) throw new UnregisteredPermissionException(node);
        return activeHandler.getOfflinePermission(player, node, context);
    }

    /** 内部专用：根据配置初始化活动权限处理器。 */
    public static void initializePermissionAPI() {
        Class<?> callerClass = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).getCallerClass();
        if (callerClass != ServerLifecycleHooks.class) {
            LOGGER.warn("{} tried to initialize the PermissionAPI, this call will be ignored.", callerClass.getName());
            return;
        }

        PermissionAPI.activeHandler = null;

        PermissionGatherEvent.Handler handlerEvent = new PermissionGatherEvent.Handler();
        NeoForge.EVENT_BUS.post(handlerEvent);
        Map<Identifier, IPermissionHandlerFactory> availableHandlers = handlerEvent.getAvailablePermissionHandlerFactories();

        try {
            Identifier selectedPermissionHandler = Identifier.parse(NeoForgeSyncedConfig.INSTANCE.permissionHandler.get());
            if (!availableHandlers.containsKey(selectedPermissionHandler)) {
                LOGGER.error("Unable to find configured permission handler {}, will use {}", selectedPermissionHandler, DefaultPermissionHandler.IDENTIFIER);
                selectedPermissionHandler = DefaultPermissionHandler.IDENTIFIER;
            }

            IPermissionHandlerFactory factory = availableHandlers.get(selectedPermissionHandler);

            PermissionGatherEvent.Nodes nodesEvent = new PermissionGatherEvent.Nodes();
            NeoForge.EVENT_BUS.post(nodesEvent);

            PermissionAPI.activeHandler = factory.create(nodesEvent.getNodes());

            if (!selectedPermissionHandler.equals(activeHandler.getIdentifier()))
                LOGGER.warn("Identifier for permission handler {} does not match registered one {}", activeHandler.getIdentifier(), selectedPermissionHandler);

            LOGGER.info("Successfully initialized permission handler {}", PermissionAPI.activeHandler.getIdentifier());
        } catch (net.minecraft.IdentifierException e) {
            LOGGER.error("Error parsing config value 'permissionHandler'", e);
        }
    }
}