package cn.neoforged.neoforge.server.permission.events;

import com.google.common.base.Preconditions;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.Identifier;
import cn.neoforged.bus.api.Event;
import cn.neoforged.neoforge.server.permission.handler.DefaultPermissionHandler;
import cn.neoforged.neoforge.server.permission.handler.IPermissionHandler;
import cn.neoforged.neoforge.server.permission.handler.IPermissionHandlerFactory;
import cn.neoforged.neoforge.server.permission.nodes.PermissionNode;

/**
 * 收集权限 API 信息的事件。
 *
 * <p>{@link Handler} 用于设置新的权限处理器；{@link Nodes} 用于注册权限节点。
 * 所有想使用的 PermissionNode 都必须注册！</p>
 */
public abstract class PermissionGatherEvent extends Event {
    /** 注册新的权限处理器；服务器配置决定使用哪一个。 */
    public static class Handler extends PermissionGatherEvent {
        private Map<Identifier, IPermissionHandlerFactory> availableHandlers = new HashMap<>();

        public Handler() {
            availableHandlers.put(DefaultPermissionHandler.IDENTIFIER, DefaultPermissionHandler::new);
        }

        public Map<Identifier, IPermissionHandlerFactory> getAvailablePermissionHandlerFactories() {
            return Collections.unmodifiableMap(availableHandlers);
        }

        public void addPermissionHandler(Identifier identifier, IPermissionHandlerFactory handlerFactory) {
            Preconditions.checkNotNull(identifier, "Permission handler identifier cannot be null!");
            Preconditions.checkNotNull(handlerFactory, "Permission handler cannot be null!");
            if (this.availableHandlers.containsKey(identifier))
                throw new IllegalArgumentException("Attempted to overwrite permission handler " + identifier + ", this is not allowed.");
            this.availableHandlers.put(identifier, handlerFactory);
        }
    }

    /** 注册权限节点；每个想使用的节点都必须注册！ */
    public static class Nodes extends PermissionGatherEvent {
        private final Set<PermissionNode<?>> nodes = new HashSet<>();

        public Nodes() {}

        public Collection<PermissionNode<?>> getNodes() {
            return Collections.unmodifiableCollection(this.nodes);
        }

        public void addNodes(PermissionNode<?>... nodes) {
            for (PermissionNode<?> node : nodes) {
                if (!this.nodes.add(node))
                    throw new IllegalArgumentException("Tried to register duplicate PermissionNode '" + node.getNodeName() + "'");
            }
        }

        public void addNodes(Iterable<PermissionNode<?>> nodes) {
            for (PermissionNode<?> node : nodes) {
                if (!this.nodes.add(node))
                    throw new IllegalArgumentException("Tried to register duplicate PermissionNode '" + node.getNodeName() + "'");
            }
        }
    }
}