package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.Music;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：音乐管理器决定情境音乐时、音乐开始播放前触发。
 *
 * <p>监听器优先级越高越早设置音乐；想让音乐优先于其他模组（如群系专属夜间音乐）可使用较低优先级。
 * 将音乐设为 {@code null} 会取消当前播放的音乐；想让音乐立即播放可使用 {@link Music#replaceCurrentMusic()}。</p>
 *
 * <p>可取消：取消不会阻止音乐被改变，而是停止向后续监听器传播并采用当前设置值；
 * 推荐改用 {@link #overrideMusic(Music)}，它会自动取消事件。</p>
 */
public class SelectMusicEvent extends Event implements ICancellableEvent {
    private @Nullable Music music;
    private final Music originalMusic;
    private final @Nullable SoundInstance playingMusic;

    public SelectMusicEvent(Music music, @Nullable SoundInstance playingMusic) {
        this.music = music;
        this.originalMusic = music;
        this.playingMusic = playingMusic;
    }

    /** {@return 原本选定的情境音乐} */
    public Music getOriginalMusic() {
        return originalMusic;
    }

    /** {@return 音乐管理器正在播放的曲目，没有则为 {@code null}} */
    @Nullable
    public SoundInstance getPlayingMusic() {
        return playingMusic;
    }

    /** {@return 将播放的音乐，{@code null} 表示取消任何正在播放的音乐} */
    @Nullable
    public Music getMusic() {
        return music;
    }

    /**
     * 更改情境音乐。设为 {@code null} 会取消当前播放的音乐；
     * 上一刻为 {@code null} 而本刻不为 {@code null} 时，给定音乐会立即播放。
     */
    public void setMusic(@Nullable Music newMusic) {
        this.music = newMusic;
    }

    /** 设置音乐并取消事件，使其他监听器不再被调用（接收已取消事件的监听器仍可覆盖）。 */
    public void overrideMusic(@Nullable Music newMusic) {
        this.music = newMusic;
        this.setCanceled(true);
    }
}
