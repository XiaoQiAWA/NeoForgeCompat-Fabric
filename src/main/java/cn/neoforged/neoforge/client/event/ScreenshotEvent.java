package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.io.IOException;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：截图已生成、尚未写入磁盘时触发。
 *
 * <p>可取消：取消后截图不写入磁盘，事件中的消息会发送到玩家聊天栏。</p>
 */
public class ScreenshotEvent extends Event implements ICancellableEvent {
    public static final Component DEFAULT_CANCEL_REASON = Component.literal("Screenshot canceled");

    private final NativeImage image;
    private File screenshotFile;

    @Nullable
    private Component resultMessage = null;

    public ScreenshotEvent(NativeImage image, File screenshotFile) {
        this.image = image;
        this.screenshotFile = screenshotFile;
        try {
            this.screenshotFile = screenshotFile.getCanonicalFile(); // 修复 Windows 上包含 \. 的路径问题
        } catch (IOException ignored) {}
    }

    /** {@return 截图的内存图像} */
    public NativeImage getImage() {
        return image;
    }

    /** {@return 截图将保存到的文件} */
    public File getScreenshotFile() {
        return screenshotFile;
    }

    /** 设置截图将保存到的新文件。 */
    public void setScreenshotFile(File screenshotFile) {
        this.screenshotFile = screenshotFile;
    }

    /** {@return 自定义取消消息，未设置时为 {@code null}} */
    @Nullable
    public Component getResultMessage() {
        return resultMessage;
    }

    /** 设置告知玩家的自定义取消消息；为 {@code null} 时使用默认取消原因。 */
    public void setResultMessage(@Nullable Component resultMessage) {
        this.resultMessage = resultMessage;
    }

    /** {@return 用于告知玩家的取消消息（无自定义消息时为默认消息）} */
    public Component getCancelMessage() {
        return getResultMessage() != null ? getResultMessage() : DEFAULT_CANCEL_REASON;
    }
}
