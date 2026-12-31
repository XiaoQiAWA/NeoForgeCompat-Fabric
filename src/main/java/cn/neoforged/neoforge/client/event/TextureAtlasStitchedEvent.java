package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;
import net.minecraft.client.renderer.texture.TextureAtlas;

/**
 * NeoForge 兼容层：纹理图集拼接完成、其中所有纹理加载完毕<b>后</b>触发。
 *
 * <p>在模组事件总线上、仅逻辑客户端触发。</p>
 */
public class TextureAtlasStitchedEvent extends Event implements IModBusEvent {
    private final TextureAtlas atlas;

    public TextureAtlasStitchedEvent(TextureAtlas atlas) {
        this.atlas = atlas;
    }

    /** {@return 纹理图集} */
    public TextureAtlas getAtlas() {
        return atlas;
    }
}
