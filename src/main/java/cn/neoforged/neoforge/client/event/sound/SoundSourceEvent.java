package cn.neoforged.neoforge.client.event.sound;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import cn.neoforged.bus.api.Event;

/**
 * NeoForge 兼容层：声音源事件基类。
 */
public abstract class SoundSourceEvent extends Event {
  private final SoundEngine engine;
  private final SoundInstance sound;
  private final Channel channel;

  protected SoundSourceEvent(SoundEngine engine, SoundInstance sound, Channel channel) {
    this.engine = engine;
    this.sound = sound;
    this.channel = channel;
  }

  public SoundEngine getEngine() {
    return engine;
  }

  public SoundInstance getSound() {
    return sound;
  }

  /**
   * NeoForge 兼容层：底层播放通道。
   *
   * <p>NeoForge 原版把 Channel 传给事件；兼容层保留该访问器。</p>
   */
  public Channel getChannel() {
    return channel;
  }
}
