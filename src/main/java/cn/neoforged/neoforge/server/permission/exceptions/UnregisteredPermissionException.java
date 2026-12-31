package cn.neoforged.neoforge.server.permission.exceptions;

import java.util.Locale;
import cn.neoforged.neoforge.server.permission.nodes.PermissionNode;

/** 查询未注册权限节点时抛出。 */
public class UnregisteredPermissionException extends RuntimeException {
    private PermissionNode<?> node;

    public UnregisteredPermissionException(PermissionNode<?> node) {
        super(String.format(Locale.ENGLISH, "Tried to query PermissionNode '%s' although it has not been Registered", node.getNodeName()));
        this.node = node;
    }

    public PermissionNode<?> getNode() {
        return node;
    }
}