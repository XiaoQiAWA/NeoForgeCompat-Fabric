package cn.neoforged.neoforge.client.event.sound;

import cn.neoforged.bus.api.Event;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;

/**
 * NeoForge 兼容层：声音相关事件的基类。
 *
 * @see SoundSourceEvent
 * @see PlaySoundEvent
 * @see SoundEngineLoadEvent
 */
public abstract class SoundEvent extends Event {
    private final SoundEngine engine;

    protected SoundEvent(SoundEngine engine) {
        this.engine = engine;
    }

    /** {@return 声音引擎} */
    public SoundEngine getEngine() {
        return engine;
    }

    /** 声音在音频通道上开始播放时的事件基类。 */
    public static abstract class SoundSourceEvent extends SoundEvent {
        private final SoundInstance sound;
        private final Channel channel;
        private final String name;

        protected SoundSourceEvent(SoundEngine engine, SoundInstance sound, Channel channel) {
            super(engine);
            this.name = sound.getIdentifier().getPath();
            this.sound = sound;
            this.channel = channel;
        }

        /** {@return 正在播放的声音} */
        public SoundInstance getSound() {
            return sound;
        }

        /** {@return 声音正在播放的音频通道} */
        public Channel getChannel() {
            return channel;
        }

        /** {@return 正在播放的声音名称，等同原始声音位置的路径} */
        public String getName() {
            return name;
        }
    }
}
