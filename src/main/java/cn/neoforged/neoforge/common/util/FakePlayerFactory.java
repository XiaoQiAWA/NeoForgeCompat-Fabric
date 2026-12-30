package cn.neoforged.neoforge.common.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;

import java.util.HashMap;
import java.util.Map;

/**
 * NeoForge 兼容层：按世界/GameProfile 缓存假玩家。
 *
 * (Freecode) 新增：真实创建并缓存 {@link FakePlayer}。
 */
public final class FakePlayerFactory {
  private static final Map<ServerLevel, Map<GameProfile, FakePlayer>> FAKE_PLAYERS = new HashMap<>();

  private FakePlayerFactory() {
  }

  public static FakePlayer get(ServerLevel level, GameProfile profile) {
    Map<GameProfile, FakePlayer> perLevel = FAKE_PLAYERS.computeIfAbsent(level, l -> new HashMap<>());
    return perLevel.computeIfAbsent(profile, p -> new FakePlayer(level, p));
  }
}
