package cn.neoforged.neoforge.client.event.sound;

import cn.neoforged.fml.event.IModBusEvent;
import net.minecraft.client.sounds.SoundEngine;

/**
 * NeoForge 兼容层：{@link SoundEngine} 构造或（重）加载时触发（游戏初始化或声音输出设备变更时）。
 *
 * <p>在模组事件总线上、仅逻辑客户端触发。</p>
 */
public class SoundEngineLoadEvent extends SoundEvent implements IModBusEvent {
    public SoundEngineLoadEvent(SoundEngine manager) {
        super(manager);
    }
}
