package cn.neoforged.neoforge.common.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.UUID;

/**
 * NeoForge 兼容层：假玩家标记类型。
 *
 * <p>Fabric 上没有自动构造的假玩家实现，这里提供一个真实的 {@link ServerPlayer}
 * 子类，构造时使用服务器与传入的 {@link GameProfile}。</p>
 *
 * (Freecode) 改造：支持公开构造并携带 GameProfile。
 */
public class FakePlayer extends ServerPlayer {
  public FakePlayer(ServerLevel level, GameProfile gameProfile) {
    super(level.getServer(), level, gameProfile != null ? gameProfile
        : new GameProfile(UUID.randomUUID(), "fake_player"),
        net.minecraft.server.level.ClientInformation.createDefault());
  }

  public FakePlayer(ServerLevel level) {
    this(level, null);
  }
}
