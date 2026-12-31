package cn.neoforged.neoforge.client.event.sound;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：声音引擎即将播放声音时触发（在任何声音检查之前）。
 *
 * <p>可通过 {@link #setSound(SoundInstance)} 更改声音，或传入 {@code null} 阻止播放。</p>
 */
public class PlaySoundEvent extends SoundEvent {
    private final String name;
    private final SoundInstance originalSound;
    @Nullable
    private SoundInstance sound;

    public PlaySoundEvent(SoundEngine manager, SoundInstance sound) {
        super(manager);
        this.originalSound = sound;
        this.name = sound.getIdentifier().getPath();
        this.setSound(sound);
    }

    /** {@return 原始声音的名称，等同原始声音位置的路径} */
    public String getName() {
        return name;
    }

    /** {@return 原本要播放的声音} */
    public SoundInstance getOriginalSound() {
        return originalSound;
    }

    /** {@return 将播放的声音，{@code null} 表示不播放任何声音} */
    @Nullable
    public SoundInstance getSound() {
        return sound;
    }

    /** 设置将播放的声音，可为 {@code null} 以阻止播放。 */
    public void setSound(@Nullable SoundInstance newSound) {
        this.sound = newSound;
    }
}
