package cn.neoforged.neoforge.client.event.sound;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;

/**
 * NeoForge 兼容层：<em>流式</em>声音播放时触发。流式声音直接从来源（如文件）边读边播，
 * 适合不宜整体载入内存的长音频（如背景音乐、唱片）。
 *
 * @see PlaySoundSourceEvent
 */
public class PlayStreamingSourceEvent extends SoundSourceEvent {
    public PlayStreamingSourceEvent(SoundEngine engine, SoundInstance sound, Channel channel) {
        super(engine, sound, channel);
    }
}
