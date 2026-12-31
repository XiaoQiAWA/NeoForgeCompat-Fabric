package cn.neoforged.neoforge.event.entity.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import cn.neoforged.bus.api.ICancellableEvent;

/**
 * This event will fire when the player is opped or deopped.
 * <p>
 * This event is cancelable which will stop the op or deop from happening.
 */
public class PermissionsChangedEvent extends PlayerEvent implements ICancellableEvent {
    private final LevelBasedPermissionSet newLevel;
    private final LevelBasedPermissionSet oldLevel;

    public PermissionsChangedEvent(ServerPlayer player, LevelBasedPermissionSet newLevel, LevelBasedPermissionSet oldLevel) {
        super(player);
        this.oldLevel = oldLevel;
        this.newLevel = newLevel;
    }

    /**
     * @return The new permission level.
     */
    public LevelBasedPermissionSet getNewLevel() {
        return newLevel;
    }

    /**
     * @return The old permission level.
     */
    public LevelBasedPermissionSet getOldLevel() {
        return oldLevel;
    }
}
