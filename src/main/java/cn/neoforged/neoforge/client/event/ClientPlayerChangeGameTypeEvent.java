package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.level.GameType;

/**
 * NeoForge 兼容层：客户端玩家收到服务器游戏模式变更通知时触发。
 */
public class ClientPlayerChangeGameTypeEvent extends Event {
    private final PlayerInfo info;
    private final GameType currentGameType;
    private final GameType newGameType;

    public ClientPlayerChangeGameTypeEvent(PlayerInfo info, GameType currentGameType, GameType newGameType) {
        this.info = info;
        this.currentGameType = currentGameType;
        this.newGameType = newGameType;
    }

    /** {@return 客户端玩家信息} */
    public PlayerInfo getInfo() {
        return info;
    }

    /** {@return 玩家当前游戏模式} */
    public GameType getCurrentGameType() {
        return currentGameType;
    }

    /** {@return 玩家新游戏模式} */
    public GameType getNewGameType() {
        return newGameType;
    }
}
