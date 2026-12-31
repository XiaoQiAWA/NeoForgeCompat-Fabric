package cn.neoforged.neoforge.client.event.sound;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;

/**
 * NeoForge 兼容层：<em>非流式</em>声音播放时触发。非流式声音在播放前完整加载进内存缓冲，
 * 适用于大多数短音效（如按钮点击声）。
 *
 * @see PlayStreamingSourceEvent
 */
public class PlaySoundSourceEvent extends SoundSourceEvent {
    public PlaySoundSourceEvent(SoundEngine engine, SoundInstance sound, Channel channel) {
        super(engine, sound, channel);
    }
}
