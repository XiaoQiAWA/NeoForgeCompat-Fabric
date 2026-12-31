package cn.neoforged.neoforge.server.permission.handler;

import java.util.Collection;
import cn.neoforged.neoforge.server.permission.nodes.PermissionNode;

@FunctionalInterface
public interface IPermissionHandlerFactory {
    IPermissionHandler create(Collection<PermissionNode<?>> permissions);
}
